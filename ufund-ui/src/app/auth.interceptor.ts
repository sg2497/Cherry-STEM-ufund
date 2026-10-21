import { inject } from '@angular/core';
import { UserService } from './user.service';
import { HttpInterceptorFn } from '@angular/common/http';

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
       const token = inject(UserService).token();

       // If a token exists, then clone the request and add on the authorization header
       if (token) {
         const cloned = req.clone({
           headers: req.headers.set('Authorization', `Bearer ${token}`)
         });

         // Then pass the cloned request to the next interceptor
         return next(cloned);
       }

       // If no token exists then just send the original request
       return next(req);
     }