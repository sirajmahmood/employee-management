import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/**
 * RFC 9457 Problem Details returned by the backend
 * (media type: application/problem+json).
 */
interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  timestamp?: string;
  /** Extension member: field name → validation message */
  errors?: Record<string, string>;
}

/**
 * Functional interceptor (Angular 17+ style).
 * Normalizes RFC 9457 problem responses into a friendly message so
 * components can just read .message instead of digging into the shape.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      let message = 'An unexpected error occurred';
      const problem = err.error as ProblemDetail | undefined;

      if (problem?.detail || problem?.title) {
        // RFC 9457: prefer detail (occurrence-specific), fall back to title
        message = problem.detail ?? problem.title!;

        // include validation field errors if present (extension member)
        if (problem.errors) {
          const fieldMessages = Object.entries(problem.errors)
            .map(([f, m]) => `${f}: ${m}`)
            .join('; ');
          message = `${message} (${fieldMessages})`;
        }
      } else if (err.status === 0) {
        message = 'Cannot reach the API gateway. Is it running on port 8081?';
      } else if (err.message) {
        message = err.message;
      }

      console.error('[HTTP error]', err.status, message);
      return throwError(() => new Error(message));
    })
  );
};
