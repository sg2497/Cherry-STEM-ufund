import { Component, inject, WritableSignal, signal, computed, OnInit, input, output} from '@angular/core';
import { Need } from '../need';
import { RouterLink } from '@angular/router';
import { UserService } from '../user.service';
import { FormsModule } from '@angular/forms';
import { BasketService } from '../basket.service';
import { Alert } from '../alert';
import { CurrencyPipe } from '@angular/common';


@Component({
  imports: [FormsModule, CurrencyPipe],
  selector: 'app-helper-tools',
  styleUrl: './helper-tools.css',
  templateUrl: './helper-tools.html',
})
export class HelperTools implements OnInit {
  protected basketService: BasketService = inject(BasketService);
  protected userService: UserService = inject(UserService);
  protected anonymous: boolean = false;
  
  // The cupboard list, passed in from UserPage so we can look up names and costs
  needs = input<Need[]>([]);

  // Tells UserPage to reload the cupboard after a checkout
  checkedOut = output<void>();

  protected error = signal<string | null>(null);


  protected alerts: WritableSignal<Alert[]> = signal<Alert[]>([]);

  protected items = computed(() =>
    Object.entries(this.basketService.basket())
      .map(([needId, quantity]) => ({
        need: this.needs().find(need => need.id === Number(needId)),
        quantity: quantity,
      }))
      .filter(item => item.need !== undefined)   // skip anything not in the cupboard list yet
  );

  /** Total cost of everything in the basket. */
  protected total = computed(() =>
    this.items().reduce((sum, item) => sum + item.need!.cost * item.quantity, 0)
  );

   ngOnInit(): void {
     this.userService.getAlerts().subscribe({
       next: (msgs) => this.alerts.set(msgs.map(msg => ({ message: msg }))),
       error: (err) => console.error('Failed to load alerts', err),
       complete: () => this.basketService.getBasket().subscribe(),
     });
   }

  /** Fund everything in the basket. */
  checkout(): void {
    this.error.set(null);
    this.basketService.checkout(this.anonymous).subscribe({
      next: () => {
        this.checkedOut.emit();           // UserPage reloads the cupboard with the new quantities
      },
      error: () => {
        this.error.set('NEEDS CHANGE SINCE CREATION UPDATE BASKET');
        this.basketService.getBasket().subscribe();   // refresh the basket with new items
        this.checkedOut.emit();                       // notify UserPage to reload the cupboard
      }
    });
  }

}
