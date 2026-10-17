import { Service, inject, Injectable } from '@angular/core';
import { SignInPage } from './sign-in-page/sign-in-page';
import {Observable, tap} from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Token } from '@angular/compiler';

interface AuthResponse {
    token:string;
}

@Service()
export class UserService {
    private http: HttpClient = inject(HttpClient);
    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }

    // sends the request for signing in and returns an observable *dont know how to do things with this yet*
    authenticate(text:string): Observable<AuthResponse>{
        console.log(this.http.post<AuthResponse>(`http://localhost:8080/users/login`, text));
        return this.http.post<AuthResponse>(`http://localhost:8080/users/login`, text);
    }


    
}
