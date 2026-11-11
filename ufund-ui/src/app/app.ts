import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { UserService } from './user.service';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('ufund-ui');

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


  goToLeaderboard() {
    this.router.navigate(['/leaderboard']); 
  }


  goToSignIn() {
    this.router.navigate(['/signin']); 
  }

  goToSignUp() {
    this.router.navigate(['/signup']); 
  }


  goHome() {
    this.router.navigate(['/CherrySTEM']);
  }

  goToCupboard() {
    this.router.navigate(['/user']);
  }
}
