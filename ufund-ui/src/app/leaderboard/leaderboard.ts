import { Component, inject, signal, WritableSignal } from '@angular/core';
import { User } from '../user';
import { UserService } from '../user.service';

@Component({
  imports: [],
  selector: 'app-leaderboard',
  styleUrl: './leaderboard.css',
  templateUrl: './leaderboard.html',
})
export class Leaderboard {
    protected users: WritableSignal<User[]> = signal<User[]>([]);
    private userService: UserService = inject(UserService);


    ngOnInit(): void {
      this.getLeaderboard();
    }

    /*
      Gets the entire leaderboard and sets users to that list
    */
    getLeaderboard(): void {
      this.userService.getUsers()
        .subscribe(users => this.users.set(users));
    }

}
