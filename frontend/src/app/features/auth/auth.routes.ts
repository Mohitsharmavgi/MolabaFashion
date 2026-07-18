import { Routes } from '@angular/router';
import { guestGuard } from '../../core/guards/guest.guard';

export const AUTH_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./auth-layout/auth-layout.component').then((m) => m.AuthLayoutComponent),
    children: [
      {
        path: 'login',
        canActivate: [guestGuard],
        loadComponent: () => import('./login/login.component').then((m) => m.LoginComponent),
        title: 'Log In | Suvastra',
      },
      {
        path: 'register',
        canActivate: [guestGuard],
        loadComponent: () => import('./register/register.component').then((m) => m.RegisterComponent),
        title: 'Create Account | Suvastra',
      },
      {
        path: 'forgot-password',
        canActivate: [guestGuard],
        loadComponent: () => import('./forgot-password/forgot-password.component').then((m) => m.ForgotPasswordComponent),
        title: 'Forgot Password | Suvastra',
      },
      {
        path: 'reset-password',
        canActivate: [guestGuard],
        loadComponent: () => import('./reset-password/reset-password.component').then((m) => m.ResetPasswordComponent),
        title: 'Reset Password | Suvastra',
      },
      {
        path: 'otp-verification',
        loadComponent: () => import('./otp-verification/otp-verification.component').then((m) => m.OtpVerificationComponent),
        title: 'Verify OTP | Suvastra',
      },
      { path: '', pathMatch: 'full', redirectTo: 'login' },
    ],
  },
];
