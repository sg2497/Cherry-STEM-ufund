import { inject } from '@angular/core';
import { UserService } from './user.service';
import { HttpInterceptorFn } from '@angular/common/http';

export const AuthInterceptor: HttpInterceptorFn = (req, next) =>
     {
       const token = inject(UserService).token();
       if (token) {
         const cloned = req.clone({
           headers: req.headers.set('Authorization', `Bearer ${token}`)
         });
         return next(cloned);
       }
       return next(req);
     }