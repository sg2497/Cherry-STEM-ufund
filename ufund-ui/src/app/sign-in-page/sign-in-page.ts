import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { SignInBox } from '../sign-in-box/sign-in-box';
import { UserService } from '../user.service';

// none: no message, credentials: wrong username or password,
// unverified: email not confirmed yet, other: server unreachable or unexpected error
type SignInError = 'none' | 'credentials' | 'unverified' | 'other';

@Component({
  imports: [SignInBox, RouterLink],
  selector: 'app-sign-in-page',
  styleUrl: './sign-in-page.css',
  templateUrl: './sign-in-page.html',
})
export class SignInPage {
  private userService: UserService = inject(UserService);
  private router = inject(Router);

  readonly busy = signal(false);
  readonly error = signal<SignInError>('none');

  // Logs in with the username and password from the sign-in box
  signIn(username: string, password: string) {
    this.busy.set(true);
    this.error.set('none');
    this.userService.login(username, password).subscribe({
      next: () => {
        this.busy.set(false);
        this.router.navigate(['/user']);
      },
      error: (err: HttpErrorResponse) => {
        this.busy.set(false);
        // AuthController.login: 401 = bad credentials, 403 = email not confirmed
        if (err.status === 401) {
          this.error.set('credentials');
        } else if (err.status === 403) {
          this.error.set('unverified');
        } else {
          this.error.set('other');
        }
      },
    });
  }
}