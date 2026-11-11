import { Service, inject, signal } from '@angular/core';
import { tap, finalize, Observable} from 'rxjs';
import { HttpClient } from '@angular/common/http';
import si from '@angular/common/locales/extra/si';
import { User } from './user';

/**
 * User service handles authentication through the login and logout operations and keeps track 
 * of the current logged in user and their credentials.
 */
@Service()
export class UserService {
    // Inject the HttpClient for making HTTP requests
    private http = inject(HttpClient);

    // Signals to store the authentication token, role, and username
    readonly token = signal<string | null>(sessionStorage.getItem('token'));
    readonly role  = signal<'MANAGER' | 'HELPER' | null>(sessionStorage.getItem('role') as any);
    readonly username = signal<string | null>(sessionStorage.getItem('username'));
    readonly id = signal<number | null>(sessionStorage.getItem('id') ? Number(sessionStorage.getItem('id')) : null);

    // Login method takes in a username and returns an observable that emits the authentication response
    login(username: string) {

    // Returns the post response observable containing the authentication token, username, and role
    return this.http.post<{ token: string; username: string; role: 'MANAGER' | 'HELPER' }>(
      'http://localhost:8080/users/login', { username })

      // Then tells us what to do with the response
      // tap takes the observable that is returned and allows us to perform side effects with the response
      .pipe(tap(res => {

      // Update the signals and sessionStorage with the response values
      this.token.set(res.token); this.role.set(res.role); this.username.set(res.username);
      sessionStorage.setItem('token', res.token);
      sessionStorage.setItem('role', res.role);
      sessionStorage.setItem('username', res.username);

      // Log the updated signal values to the console
      console.log(this.token(), this.role(), this.username());
      }));
    }

    // Logout method clears the authentication token, role, and username from both the signals and sessionStorage.
    logout() {
      // Make a post request to the logout endpoint with the current authentication token and get the response
      return this.http.post<{token: string}>(
        'http://localhost:8080/users/logout', { token: this.token() }
        
        // The response is not used directly, but the finalize operator ensures cleanup occurs after the request completes
        // The finalize operator is called regardless of whether the request succeeds or fails, ensuring cleanup occurs.
      ).pipe(finalize(() => {
        this.token.set(null);
        this.role.set(null);
        this.username.set(null);
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('role');
        sessionStorage.removeItem('username');
      }));
    }


    getUsers(): Observable<User[]> {
      return this.http.get<User[]>(`http://localhost:8080/users/helpers`);
    }
}
