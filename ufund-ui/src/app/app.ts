import { Component, signal, WritableSignal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { UserService } from './user.service';
import { Router, RouterLink } from '@angular/router';
import { User } from './user';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('ufund-ui');

  // The top donor from the leaderboard
  protected topDonor: WritableSignal<User> = signal<User>({ username: 'test', token: '', totalContribution: 0 });
  
  constructor(private userService: UserService, private router: Router) {}

  /**
   * Logs the current user out
   */
  logout() {
    this.userService.logout().subscribe(
      {
        next: () => {
          console.log('Logged out successfully');
          this.router.navigate(['/signin']);
        },
        error: (err) => {
          console.error('Logout failed', err);
          this.router.navigate(['/signin']);
        }
      }
    );
  }


  ngDoCheck(): void {
    console.log("checked")
    this.getTopDonor();
  }

  /*
  Gets the top donor from the leaderboard and sets it to the topDonor signal
  */
  getTopDonor(): void {
    this.userService.getUsers()
      .subscribe(Donors => this.topDonor.set(Donors[0]));
  }


  // Navigation to all of the pages from the nav bar

  goToLeaderboard() {
    this.router.navigate(['/leaderboard']); 
  }


  goToSignIn() {
    this.router.navigate(['/signin']); 
  }

  goToSignUp() {
    this.router.navigate(['/signup']); 
  }

  ngOnInit(): void {
    this.getTopDonor();
  }

  goHome() {
    this.router.navigate(['/CherrySTEM']);
  }

  goToCupboard() {
    this.router.navigate(['/user']);
  }
}
