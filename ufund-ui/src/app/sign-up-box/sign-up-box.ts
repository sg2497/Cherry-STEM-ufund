import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { QuestionOption, Registration, UserService } from '../user.service';

@Component({
  imports: [RouterLink],
  selector: 'app-sign-up-box',
  styleUrl: './sign-up-box.css',
  templateUrl: './sign-up-box.html',
})
export class SignUpBox implements OnInit {
  private userService = inject(UserService);

  // True while the page is waiting on the backend, so the button can't be pressed twice
  busy = input(false);

  // Sends the filled-in form to sign-up-page.ts once, when the user clicks Create Account
  submitted = output<Registration>();

  // The secret questions offered by the backend (GET /auth/questions)
  readonly questions = signal<QuestionOption[]>([]);
  readonly questionsFailed = signal(false);

  ngOnInit(): void {
    this.userService.questions().subscribe({
      next: questions => this.questions.set(questions),
      error: () => this.questionsFailed.set(true),
    });
  }

  signUp(username: HTMLInputElement, password: HTMLInputElement, email: HTMLInputElement,
         question: HTMLSelectElement, answer: HTMLInputElement) {
    if (this.busy()) {
      return;
    }
    this.submitted.emit({
      username: username.value.trim(),
      email: email.value.trim(),
      // The password is sent exactly as typed: trimming it would change the password
      password: password.value,
      // The option values are the Question enum names the backend expects, e.g. FIRST_PET
      secretQuestion: question.value,
      // The backend trims and lowercases the answer itself
      secretAnswer: answer.value,
    });
  }
}