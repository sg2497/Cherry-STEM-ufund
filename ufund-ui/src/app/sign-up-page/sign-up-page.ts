import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { SignUpBox } from '../sign-up-box/sign-up-box';
import { Registration, UserService } from '../user.service';

// idle: form showing, sending: waiting on the backend, sent: check your email,
// taken: username in use, invalid: backend rejected the form, error: server unreachable
type SignUpStatus = 'idle' | 'sending' | 'sent' | 'taken' | 'invalid' | 'error';

// The same rules AccountService.register checks on the backend
const USERNAME = /^[A-Za-z0-9_.-]{3,30}$/;
const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
const MIN_PASSWORD_LENGTH = 12;
const MAX_SECRET_BYTES = 72; // BCrypt reads at most 72 bytes

/**
 * Lists everything wrong with the form, so the user sees all of it at once
 * instead of a bare 400 from the backend.
 */
function checkRegistration(reg: Registration): string[] {
  const problems: string[] = [];
  const bytes = (s: string) => new TextEncoder().encode(s).length;
  const answer = reg.secretAnswer.trim().replace(/\s+/g, ' ');

  if (!EMAIL.test(reg.email)) {
    problems.push('Enter a valid email address.');
  }
  if (!USERNAME.test(reg.username)) {
    problems.push('Username must be 3–30 characters: letters, numbers, _ . or -');
  }
  if (reg.password.length < MIN_PASSWORD_LENGTH) {
    problems.push(`Password must be at least ${MIN_PASSWORD_LENGTH} characters.`);
  } else if (bytes(reg.password) > MAX_SECRET_BYTES) {
    problems.push('Password is too long.');
  }
  if (!reg.secretQuestion) {
    problems.push('Choose a secret question.');
  }
  if (answer.length < 2) {
    problems.push('Secret answer must be at least 2 characters.');
  } else if (bytes(answer) > MAX_SECRET_BYTES) {
    problems.push('Secret answer is too long.');
  }
  return problems;
}

@Component({
  imports: [SignUpBox, RouterLink],
  selector: 'app-sign-up-page',
  styleUrl: './sign-up-page.css',
  templateUrl: './sign-up-page.html',
})
export class SignUpPage {
  private userService = inject(UserService);

  readonly status = signal<SignUpStatus>('idle');
  readonly problems = signal<string[]>([]);

  // Checks the form, then registers the account with the backend
  signUp(registration: Registration) {
    const problems = checkRegistration(registration);
    this.problems.set(problems);
    if (problems.length > 0) {
      this.status.set('idle');
      return;
    }

    this.status.set('sending');
    this.userService.register(registration).subscribe({
      // 202 even if the email already has an account, so this page can't reveal which emails are registered
      next: () => this.status.set('sent'),
      error: (err: HttpErrorResponse) => {
        if (err.status === 409) {
          this.status.set('taken');
        } else if (err.status === 400) {
          this.status.set('invalid');
        } else {
          this.status.set('error');
        }
      },
    });
  }
}