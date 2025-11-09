import { createActionGroup, emptyProps, props } from '@ngrx/store';
import { User, LoginRequest, RegisterRequest } from '../../models/types';

export const AuthActions = createActionGroup({
  source: 'Auth',
  events: {
    // Login actions
    'Login': props<{ credentials: LoginRequest }>(),
    'Login Success': props<{ user: User; token: string }>(),
    'Login Failure': props<{ error: string }>(),

    // Register actions
    'Register': props<{ userData: RegisterRequest }>(),
    'Register Success': props<{ user: User; token: string }>(),
    'Register Failure': props<{ error: string }>(),

    // Logout actions
    'Logout': emptyProps(),
    'Logout Success': emptyProps(),
    'Logout Failure': props<{ error: string }>(),

    // Token refresh actions
    'Refresh Token': emptyProps(),
    'Refresh Token Success': props<{ token: string; refreshToken: string }>(),
    'Refresh Token Failure': props<{ error: string }>(),

    // User profile actions
    'Load User Profile': emptyProps(),
    'Load User Profile Success': props<{ user: User }>(),
    'Load User Profile Failure': props<{ error: string }>(),

    'Update User Profile': props<{ updates: Partial<User> }>(),
    'Update User Profile Success': props<{ user: User }>(),
    'Update User Profile Failure': props<{ error: string }>(),

    // Password actions
    'Change Password': props<{ currentPassword: string; newPassword: string }>(),
    'Change Password Success': emptyProps(),
    'Change Password Failure': props<{ error: string }>(),

    'Forgot Password': props<{ email: string }>(),
    'Forgot Password Success': emptyProps(),
    'Forgot Password Failure': props<{ error: string }>(),

    'Reset Password': props<{ token: string; password: string }>(),
    'Reset Password Success': emptyProps(),
    'Reset Password Failure': props<{ error: string }>(),

    // Email verification actions
    'Verify Email': props<{ token: string }>(),
    'Verify Email Success': emptyProps(),
    'Verify Email Failure': props<{ error: string }>(),

    'Resend Verification': props<{ email: string }>(),
    'Resend Verification Success': emptyProps(),
    'Resend Verification Failure': props<{ error: string }>(),

    // Clear actions
    'Clear Auth Error': emptyProps(),
    'Clear Auth State': emptyProps(),

    // Session actions
    'Check Session': emptyProps(),
    'Session Valid': emptyProps(),
    'Session Invalid': emptyProps(),
  }
});