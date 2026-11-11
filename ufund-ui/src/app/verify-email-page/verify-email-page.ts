import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { UserService } from '../user.service';

// working: confirming the link, done: email confirmed, failed: link is bad, expired or already used
type VerifyState = 'working' | 'done' | 'failed';

/**
 * Opened from the link in a confirmation email (/verify-email?token=...).
 * Sends the token to the backend to confirm the account. If the link doesn't work,
 * lets the user ask for a new one.
 */
@Component({
  imports: [RouterLink],
  selector: 'app-verify-email-page',
  styleUrl: './verify-email-page.css',
  templateUrl: './verify-email-page.html',
})
export class VerifyEmailPage implements OnInit {
  private route = inject(ActivatedRoute);
  private userService = inject(UserService);

  readonly state = signal<VerifyState>('working');

  // State of the "send a new link" form shown when the link fails
  readonly resendStatus = signal<'idle' | 'sending' | 'sent' | 'error'>('idle');

  ngOnInit(): void {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) {
      this.state.set('failed');
      return;
    }
    // The page posts the token instead of the email linking straight to the backend,
    // so email scanners that open links can't use up the token
    this.userService.verifyEmail(token).subscribe({
      next: () => this.state.set('done'),
      error: () => this.state.set('failed'),
    });
  }

  // Asks for a new confirmation link for an unconfirmed account
  resend(emailInput: HTMLInputElement): void {
    const email = emailInput.value.trim();
    if (!email) {
      return;
    }
    this.resendStatus.set('sending');
    this.userService.resendVerification(email).subscribe({
      // The backend answers 202 whether or not the email has an unconfirmed account
      next: () => this.resendStatus.set('sent'),
      error: () => this.resendStatus.set('error'),
    });
  }
}