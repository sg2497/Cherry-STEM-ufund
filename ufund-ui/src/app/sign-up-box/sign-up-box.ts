import { Component, output } from '@angular/core';
import {debounceTime, distinctUntilChanged, Subject} from 'rxjs';

@Component({
  imports: [],
  selector: 'app-sign-up-box',
  styleUrl: './sign-up-box.css',
  templateUrl: './sign-up-box.html',
})
export class SignUpBox {
  userInput = output<string>();
  private userName = new Subject<string>(); 


  // response to data being entered in the username textbox from sign-up-page.html
  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    console.log(input.value)
    this.userName.next(input.value);
  }

  signUp(username: HTMLInputElement, password: HTMLInputElement, email: HTMLInputElement) {
    console.log("Sign up button clicked");
    const usernameString = username.value.trim();
    const passwordString = password.value.trim();
    const emailString = email.value.trim();
    console.log("Username: ", usernameString, "Password: ", passwordString, "Email: ", emailString);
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
