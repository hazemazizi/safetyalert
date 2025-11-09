import { Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';
import { TypeOrmModule } from '@nestjs/typeorm';
import { User, UserSchema } from './entities/user.entity';
import { AuditLog } from './entities/audit-log.entity';
import { UsersService } from './users.service';
import { UsersController } from './users.controller';
import { AuditService } from './services/audit.service';

@Module({
  imports: [
    MongooseModule.forFeature([
      { name: User.name, schema: UserSchema },
    ]),
    TypeOrmModule.forFeature([
      AuditLog,
    ]),
  ],
  controllers: [UsersController],
  providers: [UsersService, AuditService],
  exports: [UsersService, AuditService],
})
export class UsersModule {}