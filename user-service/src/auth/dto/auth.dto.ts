import { ApiProperty } from '@nestjs/swagger';
import { IsEmail, IsString, MinLength, IsOptional, Matches } from 'class-validator';

export class LoginDto {
  @ApiProperty({ 
    description: 'User email address or username', 
    example: 'john.doe@example.com' 
  })
  @IsString()
  @MinLength(3)
  identifier: string;

  @ApiProperty({ 
    description: 'User password', 
    example: 'SecurePassword123!',
    minLength: 8
  })
  @IsString()
  @MinLength(8)
  password: string;

  @ApiProperty({ 
    description: 'Remember me for extended session', 
    example: true,
    required: false 
  })
  @IsOptional()
  rememberMe?: boolean;
}

export class RegisterDto {
  @ApiProperty({ 
    description: 'Unique username', 
    example: 'johndoe',
    minLength: 3,
    maxLength: 50 
  })
  @IsString()
  @Matches(/^[a-zA-Z0-9_]+$/, {
    message: 'Username can only contain letters, numbers, and underscores'
  })
  username: string;

  @ApiProperty({ 
    description: 'User email address', 
    example: 'john.doe@example.com' 
  })
  @IsEmail()
  email: string;

  @ApiProperty({ 
    description: 'User password (minimum 8 characters, must contain uppercase, lowercase, number, and symbol)', 
    example: 'SecurePassword123!',
    minLength: 8 
  })
  @IsString()
  @MinLength(8)
  @Matches(
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/,
    {
      message: 'Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character'
    }
  )
  password: string;

  @ApiProperty({ 
    description: 'User first name', 
    example: 'John',
    maxLength: 50 
  })
  @IsString()
  @Matches(/^[a-zA-Z\s]+$/, {
    message: 'First name can only contain letters and spaces'
  })
  firstName: string;

  @ApiProperty({ 
    description: 'User last name', 
    example: 'Doe',
    maxLength: 50 
  })
  @IsString()
  @Matches(/^[a-zA-Z\s]+$/, {
    message: 'Last name can only contain letters and spaces'
  })
  lastName: string;

  @ApiProperty({ 
    description: 'Phone number with country code', 
    example: '+1234567890',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^\+?[1-9]\d{1,14}$/, {
    message: 'Phone number must be in international format (e.g., +1234567890)'
  })
  phoneNumber?: string;
}

export class ForgotPasswordDto {
  @ApiProperty({ 
    description: 'User email address', 
    example: 'john.doe@example.com' 
  })
  @IsEmail()
  email: string;
}

export class ResetPasswordDto {
  @ApiProperty({ 
    description: 'Password reset token received via email' 
  })
  @IsString()
  token: string;

  @ApiProperty({ 
    description: 'New password', 
    example: 'NewSecurePassword123!',
    minLength: 8 
  })
  @IsString()
  @MinLength(8)
  @Matches(
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/,
    {
      message: 'Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character'
    }
  )
  newPassword: string;

  @ApiProperty({ description: 'Confirm new password', example: 'NewSecurePassword123!' })
  @IsString()
  confirmPassword: string;
}

export class ChangePasswordDto {
  @ApiProperty({ description: 'Current password', example: 'CurrentPassword123!' })
  @IsString()
  currentPassword: string;

  @ApiProperty({ 
    description: 'New password', 
    example: 'NewSecurePassword123!',
    minLength: 8 
  })
  @IsString()
  @MinLength(8)
  @Matches(
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/,
    {
      message: 'Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character'
    }
  )
  newPassword: string;

  @ApiProperty({ description: 'Confirm new password', example: 'NewSecurePassword123!' })
  @IsString()
  confirmPassword: string;
}

export class VerifyEmailDto {
  @ApiProperty({ description: 'Email verification token' })
  @IsString()
  token: string;
}

export class VerifyPhoneDto {
  @ApiProperty({ description: 'Phone verification code', example: '123456' })
  @IsString()
  @Matches(/^\d{6}$/, {
    message: 'Verification code must be 6 digits'
  })
  code: string;
}

export class ResendVerificationDto {
  @ApiProperty({ 
    description: 'Type of verification to resend', 
    example: 'email',
    enum: ['email', 'phone'] 
  })
  @IsString()
  type: 'email' | 'phone';
}

export class TwoFactorDto {
  @ApiProperty({ 
    description: 'Two-factor authentication code', 
    example: '123456',
    minLength: 6,
    maxLength: 6 
  })
  @IsString()
  @Matches(/^\d{6}$/, {
    message: 'Two-factor code must be 6 digits'
  })
  code: string;

  @ApiProperty({ 
    description: 'Login method identifier', 
    example: 'backup' 
  })
  @IsOptional()
  @IsString()
  method?: string;
}