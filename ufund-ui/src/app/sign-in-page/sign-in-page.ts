import { Component, inject,output } from '@angular/core';
import {debounceTime, distinctUntilChanged, Subject} from 'rxjs';
import { SignInBox } from '../sign-in-box/sign-in-box';
import { UserService } from '../user.service';
import { Router, RouterLink } from '@angular/router';


@Component({
  imports: [SignInBox],
  selector: 'app-sign-in-page',
  styleUrl: './sign-in-page.css',
  templateUrl: './sign-in-page.html',
})
export class SignInPage {
  private userService: UserService = inject(UserService);

  private router = inject(Router);

  // Method to handle sign-in action
  signIn(username: string) {
    username = username.trim();
    console.log(this.userService.token.toString, this.userService.role.toString);
    if (!username) return;
    // Login with the given usrname in the UserSevice.ts
    this.userService.login(username).subscribe({
      next: () => this.router.navigate(['/user']),
      error: (err) => { console.error('Error signing in', err);
        alert('You must insert a username to sign in');}
  });
}

}
