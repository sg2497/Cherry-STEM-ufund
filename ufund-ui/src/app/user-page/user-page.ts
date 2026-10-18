import { Component, inject, WritableSignal, signal } from '@angular/core';
import { Need } from '../need';
import { CupboardService } from '../cupboard.service';
import { RouterLink } from '@angular/router';
import { UserService } from '../user.service';
import {HelperTools} from '../helper-tools/helper-tools';
import { ManagerTools } from '../manager-tools/manager-tools';


@Component({
  imports: [RouterLink, HelperTools, ManagerTools],
  selector: 'app-user-page',
  styleUrl: './user-page.css',
  templateUrl: './user-page.html',
})
export class UserPage {
  private cupboardService: CupboardService = inject(CupboardService);
  private userService: UserService = inject(UserService);
  protected needs : WritableSignal<Need[]> = signal<Need[]>([]);



  getNeeds(): void{
    this.cupboardService.getNeeds()
      .subscribe(needs => this.needs.set(needs));
  }

  

}
