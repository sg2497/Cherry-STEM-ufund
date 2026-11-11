import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UserService } from '../user.service';

/**
 * Lets a user ask for a password reset link by email.
 * Always shows the same message after sending, so nobody can use this page
 * to find out which email addresses have U-Fund accounts.
 */
@Component({
  imports: [RouterLink],
  selector: 'app-forgot-password-page',
  styleUrl: './forgot-password-page.css',
  templateUrl: './forgot-password-page.html',
})
export class ForgotPasswordPage {
  private userService = inject(UserService);

  // idle: form showing, sending: waiting on the backend, sent: done, error: request failed
  readonly status = signal<'idle' | 'sending' | 'sent' | 'error'>('idle');

  // Sends the email to the backend, which emails a reset link if it has a confirmed account
  submit(emailInput: HTMLInputElement): void {
    const email = emailInput.value.trim();
    if (!email) {
      return;
    }
    this.status.set('sending');
    this.userService.requestPasswordReset(email).subscribe({
      // The backend answers 202 whether or not the email has an account
      next: () => this.status.set('sent'),
      error: () => this.status.set('error'),
    });
  }
}