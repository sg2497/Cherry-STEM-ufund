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

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    //console.log(input.value)
    this.userName.next(input.value);
  }

  ngOnInit() {
    this.userName.pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(value => {
      this.userInput.emit(value);
    });
  }
}
