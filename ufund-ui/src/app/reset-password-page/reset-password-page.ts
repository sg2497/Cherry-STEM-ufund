import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { UserService } from '../user.service';

// loading: checking the link, ready: form showing, saving: waiting on the backend,
// done: password changed, invalid: link is bad, expired or used up
type ResetState = 'loading' | 'ready' | 'saving' | 'done' | 'invalid';

/**
 * Opened from the link in a password reset email
 * Shows the account's secret question, then sets a new password if the answer is correct.
 */
@Component({
  imports: [RouterLink],
  selector: 'app-reset-password-page',
  styleUrl: './reset-password-page.css',
  templateUrl: './reset-password-page.html',
})
export class ResetPasswordPage implements OnInit {
  private route = inject(ActivatedRoute);
  private userService = inject(UserService);

  readonly state = signal<ResetState>('loading');
  readonly question = signal('');
  readonly error = signal<string | null>(null);

  // The token from the email link
  private token = '';

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token') ?? '';
    if (!this.token) {
      this.state.set('invalid');
      return;
    }
    // Asking for the question also checks that the link is still valid
    this.userService.recoveryQuestion(this.token).subscribe({
      next: question => {
        this.question.set(question);
        this.state.set('ready');
      },
      error: () => this.state.set('invalid'),
    });
  }

  // Checks the form, then sends the answer and new password to the backend
  submit(answerInput: HTMLInputElement, passwordInput: HTMLInputElement, confirmInput: HTMLInputElement): void {
    const answer = answerInput.value;
    const password = passwordInput.value; // not trimmed: a space can be part of a password
    this.error.set(null);

    // Same rules as the backend, checked here first for quicker feedback
    if (answer.trim().length < 2) {
      this.error.set('Please answer your secret question.');
      return;
    }
    if (password.length < 12) {
      this.error.set('Your new password must be at least 12 characters.');
      return;
    }
    if (new TextEncoder().encode(password).length > 72) {
      this.error.set('Your new password is too long.');
      return;
    }
    if (password !== confirmInput.value) {
      this.error.set("The two passwords don't match.");
      return;
    }

    this.state.set('saving');
    this.userService.resetPassword(this.token, answer, password).subscribe({
      next: () => this.state.set('done'),
      error: (err: HttpErrorResponse) => {
        switch (err.status) {
          case 403:
            answerInput.value = '';
            this.error.set('That answer is incorrect. After 5 wrong answers this link stops working.');
            this.state.set('ready');
            break;
          case 400:
            this.error.set("That password isn't allowed. Use at least 12 characters.");
            this.state.set('ready');
            break;
          case 410:
            this.state.set('invalid'); // expired, already used, or too many wrong answers
            break;
          default:
            this.error.set('Something went wrong. Please try again.');
            this.state.set('ready');
        }
      },
    });
  }
}