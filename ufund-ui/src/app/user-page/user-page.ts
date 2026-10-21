import { Component, inject, WritableSignal, signal, OnInit } from '@angular/core';
import { Need } from '../need';
import { CupboardService } from '../cupboard.service';
import { RouterLink } from '@angular/router';
import { UserService } from '../user.service';
import { BasketService } from '../basket.service';
import { HelperTools} from '../helper-tools/helper-tools';
import { ManagerTools } from '../manager-tools/manager-tools';
import { FormsModule } from '@angular/forms';



@Component({
  imports: [RouterLink, HelperTools, ManagerTools, FormsModule],
  selector: 'app-user-page',
  styleUrl: './user-page.css',
  templateUrl: './user-page.html',
})
export class UserPage implements OnInit {
  private basketService: BasketService = inject(BasketService);
  private cupboardService: CupboardService = inject(CupboardService);
  protected userService: UserService = inject(UserService);
  protected needs : WritableSignal<Need[]> = signal<Need[]>([]);
  isEditing: boolean = false;
  protected error = signal<string | null>(null);


  ngOnInit(): void{
    this.getNeeds();
  }

  toggleEdit(){
    if (this.isEditing == true){
      console.log("editing");
    }
    this.isEditing = !this.isEditing;
  }

  onInput(event: Event) {
    const input = (event.target as HTMLInputElement).value.trim();

    // If the input is empty, fetch all needs
    if(!input){
      this.getNeeds();
      return;
    }
    
    // Otherwise, search for needs matching the input
    this.cupboardService.searchNeeds(input)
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

  addToFundingBasket(id:number, amount:string): void{
    console.log(`Adding need with ID ${id} and amount ${amount} to funding basket.`);
    // Convert the amount to a number
    const quantity = Number(amount);

    // Check if the quantity is a valid integer that is greater than 1
    if (!Number.isInteger(quantity) || quantity < 1) {
      console.error(`Invalid quantity: ${amount}`);
      return;
    }

    // If passes the test then add to basket
    this.basketService.addToBasket(id, quantity)
      .subscribe(() => this.basketService.getBasket());
  }

  isInBasket(needId: number): boolean {
    return needId in this.basketService.basket();
  }
}
