import { Component, inject, WritableSignal, signal, OnInit } from '@angular/core';
import { Need } from '../need';
import { CupboardService } from '../cupboard.service';
import { RouterLink } from '@angular/router';
import { UserService } from '../user.service';
import { HelperTools} from '../helper-tools/helper-tools';
import { ManagerTools } from '../manager-tools/manager-tools';



@Component({
  imports: [RouterLink, HelperTools, ManagerTools],
  selector: 'app-user-page',
  styleUrl: './user-page.css',
  templateUrl: './user-page.html',
})
export class UserPage implements OnInit {
  private cupboardService: CupboardService = inject(CupboardService);
  protected userService: UserService = inject(UserService);
  protected needs : WritableSignal<Need[]> = signal<Need[]>([]);

  ngOnInit(): void{
    this.getNeeds();
  }

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    this.cupboardService.searchNeeds(input.value)
      .subscribe(needs => this.needs.set(needs));
  }
  
  getNeeds(): void{
    this.cupboardService.getNeeds()
      .subscribe(needs => this.needs.set(needs));
  }

  deleteNeed(needName: string): void{
    this.cupboardService.deleteNeed(needName)
      .subscribe(() => this.getNeeds());
  }

  updateNeed(need: Need): void{
    this.cupboardService.updateNeed(need)
      .subscribe(() => this.getNeeds());
  }

  addToFundingBasket(need:string, amount:string): void{
      console.log(need, +amount);
  }

}
