import { Component } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-sign-in-page',
  styleUrl: './sign-in-page.css',
  templateUrl: './sign-in-page.html',
})
export class SignInPage {

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    console.log(input.value)
  }

}
