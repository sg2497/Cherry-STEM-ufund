import { Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';

/** What the sign-in box hands to the sign-in page. */
export interface SignInCredentials {
  username: string;
  password: string;
}

@Component({
  imports: [RouterLink],
  selector: 'app-sign-in-box',
  styleUrl: './sign-in-box.css',
  templateUrl: './sign-in-box.html',
})
export class SignInBox {
  // True while the page is waiting on the backend, so the button can't be pressed twice
  busy = input(false);

  // Sends the username and password to sign-in-page.ts once, when the user signs in
  submitted = output<SignInCredentials>();

  // Called by the Sign In button and by pressing Enter in the password box
  signIn(username: HTMLInputElement, password: HTMLInputElement) {
    const usernameString = username.value.trim();
    // The password is sent exactly as typed: trimming it would change the password
    const passwordString = password.value;
    if (!usernameString || !passwordString || this.busy()) {
      return;
    }
    this.submitted.emit({ username: usernameString, password: passwordString });
  }

}