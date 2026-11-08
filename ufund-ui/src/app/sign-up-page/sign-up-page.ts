import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { SignUpBox } from '../sign-up-box/sign-up-box';


@Component({
  imports: [SignUpBox],
  selector: 'app-sign-up-page',
  styleUrl: './sign-up-page.css',
  templateUrl: './sign-up-page.html',
})
export class SignUpPage {


  signUp(username: string ) {
    console.log("Sign up button clicked");
  }
}
