import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, finalize, map, of, switchMap, tap } from 'rxjs';
import { User } from './user';

const API = 'http://localhost:8080';

export type Role = 'MANAGER' | 'HELPER';
export interface CurrentUser { id: number; username: string; role: Role; }
export interface QuestionOption { id: string; text: string; }
export interface Registration {
  username: string;
  email: string;
  password: string;
  secretQuestion: string;
  secretAnswer: string;
}

/**
 * Talks to the backend about accounts and keeps track of who is logged in.
 * Never sees the session token: the browser stores it in an HttpOnly cookie.
 */
@Service()
export class UserService {
  private http = inject(HttpClient);

  readonly id = signal<number | null>(null);
  readonly username = signal<string | null>(null);
  readonly role = signal<Role | null>(null);

  /** Runs once at startup: gets a CSRF cookie, then asks the backend who is logged in. */
  init(): Observable<void> {
    return this.http.get<void>(`${API}/auth/csrf`).pipe(
      switchMap(() => this.http.get<CurrentUser>(`${API}/users/me`)),
      tap(user => this.setUser(user)),
      map(() => undefined),
      catchError(() => {
        this.setUser(null); // 401 from /users/me just means nobody is logged in
        return of(undefined);
      })
    );
  }

  login(username: string, password: string): Observable<CurrentUser> {
    return this.http.post<CurrentUser>(`${API}/auth/login`, { username, password })
      .pipe(tap(user => this.setUser(user)));
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${API}/auth/logout`, {})
      .pipe(finalize(() => this.setUser(null)));
  }

  questions(): Observable<QuestionOption[]> {
    return this.http.get<QuestionOption[]>(`${API}/auth/questions`);
  }

  register(registration: Registration): Observable<void> {
    return this.http.post<void>(`${API}/auth/register`, registration);
  }

  verifyEmail(token: string): Observable<void> {
    return this.http.post<void>(`${API}/auth/verify`, { token });
  }

  resendVerification(email: string): Observable<void> {
    return this.http.post<void>(`${API}/auth/verify/resend`, { email });
  }

  requestPasswordReset(email: string): Observable<void> {
    return this.http.post<void>(`${API}/auth/recovery`, { email });
  }

  recoveryQuestion(token: string): Observable<string> {
    return this.http.post<{ question: string }>(`${API}/auth/recovery/question`, { token })
      .pipe(map(res => res.question));
  }

  resetPassword(token: string, secretAnswer: string, newPassword: string): Observable<void> {
    return this.http.post<void>(`${API}/auth/recovery/reset`, { token, secretAnswer, newPassword });
  }

  /** Forgets the logged-in user locally, e.g. after the session expires. */
  clear(): void {
    this.setUser(null);
  }

  private setUser(user: CurrentUser | null): void {
    this.id.set(user?.id ?? null);
    this.username.set(user?.username ?? null);
    this.role.set(user?.role ?? null);
  }

  getUsers(): Observable<User[]> {
      return this.http.get<User[]>(`${API}/users/helpers`);
  }

  getAlerts(): Observable<string[]> {
    return this.http.get<string[]>(`${API}/users/alerts`);
  }
  
}
