import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { TokenStorageService } from '../services/token-storage.service';

const PUBLIC_PATH_FRAGMENTS = ['/auth/login', '/auth/register', '/auth/refresh-token', '/auth/forgot-password', '/auth/reset-password', '/auth/otp'];

let refreshInProgress: Observable<unknown> | null = null;

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const tokenStorage = inject(TokenStorageService);
  const authService = inject(AuthService);
  const router = inject(Router);

  const isPublicAuthCall = PUBLIC_PATH_FRAGMENTS.some((fragment) => req.url.includes(fragment));
  const accessToken = tokenStorage.getAccessToken();

  const authorizedReq = accessToken && !isPublicAuthCall
    ? req.clone({ setHeaders: { Authorization: `Bearer ${accessToken}` } })
    : req;

  return next(authorizedReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status !== 401 || isPublicAuthCall || !tokenStorage.getRefreshToken()) {
        return throwError(() => error);
      }

      if (!refreshInProgress) {
        refreshInProgress = authService.refreshToken();
      }

      return refreshInProgress.pipe(
        switchMap(() => {
          refreshInProgress = null;
          const newToken = tokenStorage.getAccessToken();
          const retriedReq = req.clone({ setHeaders: { Authorization: `Bearer ${newToken}` } });
          return next(retriedReq);
        }),
        catchError((refreshError) => {
          refreshInProgress = null;
          tokenStorage.clear();
          router.navigate(['/auth/login']);
          return throwError(() => refreshError);
        }),
      );
    }),
  );
};
