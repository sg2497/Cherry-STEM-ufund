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

/**
 * The purpose of the UserPage component is to provide the functional user interface for both managers 
 * and helpers when concerning needs in the cupboard and how they can manage and fulfill them.
 */
export class UserPage implements OnInit {

  // Services injected for managing the user's basket, cupboard, and information.
  private basketService: BasketService = inject(BasketService);
  private cupboardService: CupboardService = inject(CupboardService);
  protected userService: UserService = inject(UserService);

  // Signal holding the list of needs for the user.
  protected needs : WritableSignal<Need[]> = signal<Need[]>([]);

  // Whether a user is currently editing a need
  isEditing: boolean = false;


  // Signal holding any error messages related to user actions.
  protected error = signal<string | null>(null);
  protected readonly Math = Math;


  // On initialization, get all needs from the cupboard
  ngOnInit(): void{
    this.getNeeds();
  }

  // Toggle the editing state for a need.
  toggleEdit(need: Need): void {

    // Log the current editing state before toggling it.
    if (need.editing == true){
      console.log("editing");
    }

    // Then toggle the editing state.
    need.editing = !need.editing;
  }

  /**
   * Handles input in the searchbox when a user is searching for needs
   * @param event | The input event triggered by the user typing in the searchbox.
   * @returns | void
   */
  onInput(event: Event) {

    // Extract the input value from the event and trim all whitespace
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
  
  // Fetch the list of needs from the cupboard.
  getNeeds(): void{
    this.cupboardService.getNeeds()
      .subscribe(needs => this.needs.set(needs));
  }

  // /**
  //  * Deletes a need from the cupboard by its ID.
  //  * @param needId | The ID of the need to delete
  //  */
  // deleteNeed(needId: number): void{
  //   this.cupboardService.deleteNeed(needId)
  //     .subscribe(() => this.getNeeds());
  // }


  deleteNeed(needId: number): void {
  if (!confirm('Are you sure you want to delete this need? This can\'t be undone.')) {
    return;
  }
  this.cupboardService.deleteNeed(needId)
    .subscribe(() => this.getNeeds());
  }

  
  /**
 * Validates the edited cost, then saves the need and leaves edit mode.
 * @param need | The need being edited.
 */
saveNeed(need: Need): void {
  if (!/^\d+(\.\d{1,2})?$/.test(String(need.cost)) || need.cost <= 0) {
    this.error.set('Cost must be greater than zero with at most two decimal places');
    return;   // stay in edit mode
  }
  this.error.set(null);
  this.toggleEdit(need);
  this.updateNeed(need);
}

/**
 * Updates an existing need in the cupboard.
 * @param need | The need object containing updated information.
 */
updateNeed(need: Need): void {
  this.cupboardService.updateNeed(need).subscribe({
    next: () => this.getNeeds(),
    error: () => {
      this.error.set('The need could not be updated.');
      this.getNeeds();   // put the real values back on the card
    }
  });
}

  /**
   * Adds a need, via Id and specified quantity, to a helper's funding basket, ensuring the quantity is valid before attempting to add.
   * @param id | The id of the need to be added to the funding basket
   * @param amount | The specified quantity of the need to be added to the funding basket (as a string on input).
   * @returns | void
   */
  addToFundingBasket(id:number, amount:string): void{
    // Log the action of adding a need to the funding basket.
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

  /**
   * Helper method to check if a need is already in the funding basket.
   * @param needId | The ID of the need to check in the funding basket.
   * @returns | A boolean indicating whether that need is in the funding basket.
   */
  isInBasket(needId: number): boolean {
    return needId in this.basketService.basket();
  }

  /**
   * Checks if the input quantity is within number value
   * @param event keyboard input
   */
  checkValid(event: KeyboardEvent) {
    if (['e', 'E', '+', '-'].includes(event.key)) {
      event.preventDefault();
    }
  }

  clamp(value: number | null, min: number, max: number): number {
    const n = Number(value);
    if (isNaN(n)) return min;
    return Math.min(Math.max(n, min), max);
  }
}
