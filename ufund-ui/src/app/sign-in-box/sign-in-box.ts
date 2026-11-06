import { Component, output } from '@angular/core';
import {debounceTime, distinctUntilChanged, Subject} from 'rxjs';

@Component({
  imports: [],
  selector: 'app-sign-in-box',
  styleUrl: './sign-in-box.css',
  templateUrl: './sign-in-box.html',
})
export class SignInBox {
  userInput = output<string>();
  private userName = new Subject<string>(); 


  // response to data being entered in the username textbox from sign-in-page.html
  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    console.log(input.value)
    this.userName.next(input.value);
  }

  signIn(username: HTMLInputElement, password: HTMLInputElement) {
    console.log("Sign in button clicked");
    const usernameString = username.value.trim();
    const passwordString = password.value.trim();
    console.log("Username: ", usernameString, "Password: ", passwordString);
    this.userName.next(usernameString);

  }



  // Not really sure what this is for quite yet
  ngOnInit() {
    this.userName.pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(value => {
      this.userInput.emit(value);
    });
  }
}
