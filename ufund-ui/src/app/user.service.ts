import { Service, inject, Injectable, signal } from '@angular/core';
import { SignInPage } from './sign-in-page/sign-in-page';
import {Observable, tap, finalize} from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Token } from '@angular/compiler';

@Service()
export class UserService {
    // Inject the HttpClient for making HTTP requests
    private http = inject(HttpClient);

    // Signals to store the authentication token and user role
    readonly token = signal<string | null>(sessionStorage.getItem('token'));
    readonly role  = signal<'MANAGER' | 'HELPER' | null>(sessionStorage.getItem('role') as any);
    readonly username = signal<string | null>(sessionStorage.getItem('username'));

    // Login method takes in a username and returns an observable that emits the authentication response
    login(username: string) {
    return this.http.post<{ token: string; username: string; role: 'MANAGER' | 'HELPER' }>(
      'http://localhost:8080/users/login', { username })
      // On tap the signal values are updated and stored in the sessionStorage
      .pipe(tap(res => {
      this.token.set(res.token); this.role.set(res.role); this.username.set(res.username);
      sessionStorage.setItem('token', res.token);
      sessionStorage.setItem('role', res.role);
      sessionStorage.setItem('username', res.username);
      console.log(this.token(), this.role(), this.username());
      }));
    }

    logout() {
      return this.http.post<{token: string}>(
        'http://localhost:8080/users/logout', { token: this.token() }
      ).pipe(finalize(() => {
        this.token.set(null);
        this.role.set(null);
        this.username.set(null);
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('role');
      }));
    }
}
