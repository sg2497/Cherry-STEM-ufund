import { inject } from '@angular/core';
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { UserService } from './user.service';

const UNSAFE_METHODS = ['POST', 'PUT', 'PATCH', 'DELETE'];

/**
 * The purpose of the AuthInterceptor is to take each outgoing HTTP request and add the Authorization header if a token is available.
 * 
 * @param req The outgoing HTTP request.
 * @param next The next interceptor after this one
 * @returns the HTTP request with the authorization header included if a token is avaialable.
 */
export const AuthInterceptor: HttpInterceptorFn = (req, next) =>
     {
      // Inject the UserService in order to retrieve the current token
      const users = inject(UserService);
      const router = inject(Router);

      let headers = req.headers;
      const csrfToken = readCookie('XSRF-TOKEN');
      if (csrfToken && UNSAFE_METHODS.includes(req.method)) {
        headers = headers.set('X-XSRF-TOKEN', csrfToken);
      }


      return next(req.clone({ withCredentials: true, headers })).pipe(
      catchError((error: HttpErrorResponse) => {
        const isAuthCall = req.url.includes('/auth/') || req.url.endsWith('/users/me');
        if (error.status === 401 && !isAuthCall) {
          users.clear();
          router.navigate(['/signin']);
        }
        return throwError(() => error);
    })
  );
};

/**
 * Reads a cookie by name and returns its decoded value.
 * @param name The name of the cookie to read.
 * @returns The decoded cookie value, or null if the cookie is not found.
 */
function readCookie(name: string): string | null {
  const prefix = name + '=';
  const cookie = document.cookie.split('; ').find(c => c.startsWith(prefix));
  return cookie ? decodeURIComponent(cookie.substring(prefix.length)) : null;
}