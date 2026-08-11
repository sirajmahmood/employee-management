import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/**
 * Functional interceptor (Angular 17+ style).
 * Normalizes backend errors into a friendlier message so components
 * can just read .message instead of digging into the nested shape.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      let message = 'An unexpected error occurred';

      if (err.error?.message) {
        // backend ErrorResponse shape
        message = err.error.message;

        // include validation field errors if present
        if (err.error.validationErrors) {
          const fieldMessages = Object.entries(err.error.validationErrors)
            .map(([f, m]) => `${f}: ${m}`)
            .join('; ');
          message = `${message} (${fieldMessages})`;
        }
      } else if (err.status === 0) {
        message = 'Cannot reach the backend. Is it running on port 8080?';
      } else if (err.message) {
        message = err.message;
      }

      console.error('[HTTP error]', err.status, message);
      return throwError(() => new Error(message));
    })
  );
};
