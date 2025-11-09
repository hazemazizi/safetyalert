import { Injectable, UnauthorizedException, BadRequestException, ConflictException } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { ConfigService } from '@nestjs/config';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import * as bcrypt from 'bcrypt';
import { randomBytes, createHash } from 'crypto';
import { User, UserRole, UserStatus } from '../users/entities/user.entity';
import { LoginDto, RegisterDto, ForgotPasswordDto, ResetPasswordDto, ChangePasswordDto } from './dto/auth.dto';
import { CreateUserDto } from '../users/dto/user.dto';
import { AuditService } from '../users/services/audit.service';
import { AuditEventType, AuditSeverity } from '../users/entities/audit-log.entity';

export interface JwtPayload {
  sub: string;
  username: string;
  email: string;
  role: UserRole;
  iat?: number;
  exp?: number;
}

export interface AuthResult {
  user: User;
  accessToken: string;
  refreshToken?: string;
  expiresIn: number;
  tokenType: string;
}

@Injectable()
export class AuthService {
  private readonly saltRounds: number;
  private readonly jwtSecret: string;
  private readonly jwtExpiresIn: string;
  private readonly sessionMaxAge: number;

  constructor(
    @InjectModel(User.name) private userModel: Model<User>,
    private jwtService: JwtService,
    private configService: ConfigService,
    private auditService: AuditService,
  ) {
    this.saltRounds = this.configService.get<number>('auth.bcrypt.saltRounds', 12);
    this.jwtSecret = this.configService.get<string>('auth.jwt.secret');
    this.jwtExpiresIn = this.configService.get<string>('auth.jwt.expiresIn', '24h');
    this.sessionMaxAge = this.configService.get<number>('auth.session.maxAge', 86400000);
  }

  async validateUser(identifier: string, password: string): Promise<User> {
    try {
      // Find user by email or username
      const user = await this.userModel.findOne({
        $or: [
          { email: identifier.toLowerCase() },
          { username: identifier.toLowerCase() }
        ]
      }).exec();

      if (!user) {
        throw new UnauthorizedException('Invalid credentials');
      }

      // Check if account is locked
      if (user.isAccountLocked()) {
        await this.auditService.logEvent({
          userId: user._id.toString(),
          eventType: AuditEventType.FAILED_LOGIN_ATTEMPT,
          severity: AuditSeverity.HIGH,
          description: 'Login attempt on locked account',
          ipAddress: null, // Will be set by interceptor
        });
        throw new UnauthorizedException('Account is temporarily locked due to multiple failed login attempts');
      }

      // Check account status
      if (user.status === UserStatus.SUSPENDED) {
        throw new UnauthorizedException('Account is suspended');
      }

      if (user.status === UserStatus.INACTIVE) {
        throw new UnauthorizedException('Account is inactive');
      }

      // Verify password
      const isPasswordValid = await bcrypt.compare(password, user.password);
      if (!isPasswordValid) {
        user.incrementFailedAttempts();
        await user.save();

        await this.auditService.logEvent({
          userId: user._id.toString(),
          eventType: AuditEventType.FAILED_LOGIN_ATTEMPT,
          severity: AuditSeverity.MEDIUM,
          description: `Failed login attempt. Attempts: ${user.failedLoginAttempts}`,
          ipAddress: null, // Will be set by interceptor
        });

        throw new UnauthorizedException('Invalid credentials');
      }

      // Reset failed attempts on successful password verification
      user.resetFailedAttempts();
      await user.save();

      return user;
    } catch (error) {
      if (error instanceof UnauthorizedException) {
        throw error;
      }
      throw new UnauthorizedException('Authentication failed');
    }
  }

  async login(loginDto: LoginDto, request: any): Promise<AuthResult> {
    const { identifier, password, rememberMe } = loginDto;

    const user = await this.validateUser(identifier, password);

    // Check if email is verified
    if (!user.isVerified && !user.emailVerifiedAt) {
      throw new UnauthorizedException('Please verify your email address before logging in');
    }

    // Generate tokens
    const payload: JwtPayload = {
      sub: user._id.toString(),
      username: user.username,
      email: user.email,
      role: user.role,
    };

    const accessToken = this.jwtService.sign(payload, {
      expiresIn: rememberMe ? '7d' : this.jwtExpiresIn,
    });

    // Update last login
    user.lastLoginAt = new Date();
    await user.save();

    // Log successful login
    await this.auditService.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.USER_LOGIN,
      severity: AuditSeverity.LOW,
      description: `User logged in${rememberMe ? ' (remember me)' : ''}`,
      metadata: {
        rememberMe,
        loginMethod: 'password',
      },
      ipAddress: request.ip,
      userAgent: request.headers['user-agent'],
    });

    return {
      user,
      accessToken,
      expiresIn: this.getExpirationTime(rememberMe ? '7d' : this.jwtExpiresIn),
      tokenType: 'Bearer',
    };
  }

  async register(registerDto: RegisterDto, request: any): Promise<AuthResult> {
    const { username, email, password, firstName, lastName, phoneNumber } = registerDto;

    // Check if user already exists
    const existingUser = await this.userModel.findOne({
      $or: [
        { email: email.toLowerCase() },
        { username: username.toLowerCase() }
      ]
    }).exec();

    if (existingUser) {
      const field = existingUser.email === email.toLowerCase() ? 'email' : 'username';
      throw new ConflictException(`A user with this ${field} already exists`);
    }

    // Hash password
    const hashedPassword = await bcrypt.hash(password, this.saltRounds);

    // Create user
    const createUserDto: CreateUserDto = {
      username: username.toLowerCase(),
      email: email.toLowerCase(),
      password: hashedPassword,
      firstName: firstName.trim(),
      lastName: lastName.trim(),
      phoneNumber: phoneNumber?.trim(),
    };

    const user = new this.userModel(createUserDto);
    await user.save();

    // Generate email verification token
    const emailVerificationToken = this.generateSecureToken();
    user.emailVerificationToken = emailVerificationToken;
    user.emailVerificationExpires = new Date(Date.now() + 24 * 60 * 60 * 1000); // 24 hours
    await user.save();

    // Generate JWT token
    const payload: JwtPayload = {
      sub: user._id.toString(),
      username: user.username,
      email: user.email,
      role: user.role,
    };

    const accessToken = this.jwtService.sign(payload, {
      expiresIn: '2h', // Shorter for unverified users
    });

    // Log user creation
    await this.auditService.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.USER_CREATED,
      severity: AuditSeverity.MEDIUM,
      description: 'New user registered',
      metadata: {
        registrationMethod: 'email',
        phoneProvided: !!phoneNumber,
      },
      ipAddress: request.ip,
      userAgent: request.headers['user-agent'],
    });

    // TODO: Send verification email
    // await this.emailService.sendVerificationEmail(user.email, emailVerificationToken);

    return {
      user,
      accessToken,
      expiresIn: this.getExpirationTime('2h'),
      tokenType: 'Bearer',
    };
  }

  async forgotPassword(forgotPasswordDto: ForgotPasswordDto, request: any): Promise<void> {
    const { email } = forgotPasswordDto;

    const user = await this.userModel.findOne({ email: email.toLowerCase() }).exec();
    
    if (!user) {
      // Don't reveal if email exists - just return success
      return;
    }

    // Generate reset token
    const resetPasswordToken = this.generateSecureToken();
    user.resetPasswordToken = resetPasswordToken;
    user.resetPasswordExpires = new Date(Date.now() + 60 * 60 * 1000); // 1 hour
    await user.save();

    // Log password reset request
    await this.auditService.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.PASSWORD_RESET_REQUESTED,
      severity: AuditSeverity.MEDIUM,
      description: 'Password reset requested',
      ipAddress: request.ip,
      userAgent: request.headers['user-agent'],
    });

    // TODO: Send password reset email
    // await this.emailService.sendPasswordResetEmail(user.email, resetPasswordToken);
  }

  async resetPassword(resetPasswordDto: ResetPasswordDto, request: any): Promise<void> {
    const { token, newPassword } = resetPasswordDto;

    // Find user with valid reset token
    const user = await this.userModel.findOne({
      resetPasswordToken: token,
      resetPasswordExpires: { $gt: new Date() }
    }).exec();

    if (!user) {
      throw new BadRequestException('Invalid or expired reset token');
    }

    // Hash new password
    const hashedPassword = await bcrypt.hash(newPassword, this.saltRounds);

    // Update password and clear reset token
    user.password = hashedPassword;
    user.resetPasswordToken = undefined;
    user.resetPasswordExpires = undefined;
    user.resetFailedAttempts();
    await user.save();

    // Log password reset
    await this.auditService.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.PASSWORD_RESET_COMPLETED,
      severity: AuditSeverity.HIGH,
      description: 'Password reset completed',
      ipAddress: request.ip,
      userAgent: request.headers['user-agent'],
    });

    // TODO: Send password reset confirmation email
    // await this.emailService.sendPasswordResetConfirmationEmail(user.email);
  }

  async changePassword(userId: string, changePasswordDto: ChangePasswordDto, request: any): Promise<void> {
    const { currentPassword, newPassword } = changePasswordDto;

    const user = await this.userModel.findById(userId).exec();
    if (!user) {
      throw new UnauthorizedException('User not found');
    }

    // Verify current password
    const isCurrentPasswordValid = await bcrypt.compare(currentPassword, user.password);
    if (!isCurrentPasswordValid) {
      throw new BadRequestException('Current password is incorrect');
    }

    // Hash new password
    const hashedPassword = await bcrypt.hash(newPassword, this.saltRounds);

    // Update password
    user.password = hashedPassword;
    await user.save();

    // Log password change
    await this.auditService.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.USER_PASSWORD_CHANGED,
      severity: AuditSeverity.HIGH,
      description: 'Password changed by user',
      ipAddress: request.ip,
      userAgent: request.headers['user-agent'],
    });

    // TODO: Send password change confirmation email
    // await this.emailService.sendPasswordChangeConfirmationEmail(user.email);
  }

  async verifyEmail(token: string, request: any): Promise<void> {
    const user = await this.userModel.findOne({
      emailVerificationToken: token,
      emailVerificationExpires: { $gt: new Date() }
    }).exec();

    if (!user) {
      throw new BadRequestException('Invalid or expired verification token');
    }

    // Mark email as verified
    user.isVerified = true;
    user.emailVerifiedAt = new Date();
    user.emailVerificationToken = undefined;
    user.emailVerificationExpires = undefined;
    await user.save();

    // Log email verification
    await this.auditService.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.USER_EMAIL_VERIFIED,
      severity: AuditSeverity.MEDIUM,
      description: 'Email address verified',
      ipAddress: request.ip,
      userAgent: request.headers['user-agent'],
    });

    // TODO: Send welcome email
    // await this.emailService.sendWelcomeEmail(user.email, user.firstName);
  }

  async resendVerification(email: string, type: 'email' | 'phone', request: any): Promise<void> {
    const user = await this.userModel.findOne({ email: email.toLowerCase() }).exec();
    
    if (!user) {
      throw new BadRequestException('User not found');
    }

    if (type === 'email') {
      // Generate new email verification token
      const emailVerificationToken = this.generateSecureToken();
      user.emailVerificationToken = emailVerificationToken;
      user.emailVerificationExpires = new Date(Date.now() + 24 * 60 * 60 * 1000); // 24 hours
      await user.save();

      // Log email verification resend
      await this.auditService.logEvent({
        userId: user._id.toString(),
        eventType: AuditEventType.EMAIL_VERIFICATION_SENT,
        severity: AuditSeverity.LOW,
        description: 'Email verification resent',
        ipAddress: request.ip,
        userAgent: request.headers['user-agent'],
      });

      // TODO: Send verification email
      // await this.emailService.sendVerificationEmail(user.email, emailVerificationToken);
    }

    // TODO: Implement phone verification resend
    // if (type === 'phone') {
    //   const phoneVerificationCode = this.generateVerificationCode();
    //   // Save code and send SMS
    // }
  }

  async validateToken(token: string): Promise<User> {
    try {
      const payload = this.jwtService.verify(token, { secret: this.jwtSecret });
      const user = await this.userModel.findById(payload.sub).exec();
      
      if (!user) {
        throw new UnauthorizedException('User not found');
      }

      if (user.status === UserStatus.SUSPENDED) {
        throw new UnauthorizedException('Account is suspended');
      }

      return user;
    } catch (error) {
      throw new UnauthorizedException('Invalid token');
    }
  }

  async refreshToken(user: User): Promise<AuthResult> {
    const payload: JwtPayload = {
      sub: user._id.toString(),
      username: user.username,
      email: user.email,
      role: user.role,
    };

    const accessToken = this.jwtService.sign(payload, {
      expiresIn: this.jwtExpiresIn,
    });

    return {
      user,
      accessToken,
      expiresIn: this.getExpirationTime(this.jwtExpiresIn),
      tokenType: 'Bearer',
    };
  }

  private generateSecureToken(): string {
    return randomBytes(32).toString('hex');
  }

  private getExpirationTime(expiresIn: string): number {
    // Convert duration string to seconds
    const duration = expiresIn.toLowerCase();
    if (duration.includes('h')) {
      return parseInt(duration) * 3600;
    } else if (duration.includes('d')) {
      return parseInt(duration) * 24 * 3600;
    } else if (duration.includes('m')) {
      return parseInt(duration) * 60;
    }
    return 3600; // Default 1 hour
  }
}