import { Component, inject,output } from '@angular/core';
import {debounceTime, distinctUntilChanged, Subject} from 'rxjs';
import { SignInBox } from '../sign-in-box/sign-in-box';
import { UserService } from '../user.service';
import { RouterLink } from '@angular/router';


@Component({
  imports: [SignInBox],
  selector: 'app-sign-in-page',
  styleUrl: './sign-in-page.css',
  templateUrl: './sign-in-page.html',
})
export class SignInPage {
  private userService: UserService = inject(UserService);

  // gets the data to sign-in-box.ts
  signIn(text: string): void{
    text = text.trim();
    this.userService.authenticate(text)
  }

}
