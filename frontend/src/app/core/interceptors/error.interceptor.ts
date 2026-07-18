import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ApiErrorResponse } from '../models/api-response.model';
import { ToastService } from '../services/toast.service';

/**
 * Surfaces a toast for any error that isn't a field-level validation error (those are handled
 * inline by the submitting form) and isn't a 401 (handled by the auth interceptor's refresh/redirect flow).
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const body = error.error as ApiErrorResponse | undefined;
      const hasFieldErrors = !!body?.validationErrors?.length;

      if (error.status !== 401 && !hasFieldErrors) {
        const message = body?.message || 'Something went wrong. Please try again.';
        toast.error(message);
      }

      return throwError(() => error);
    }),
  );
};
