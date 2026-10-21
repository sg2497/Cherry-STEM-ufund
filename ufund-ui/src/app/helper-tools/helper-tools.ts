import { Component, inject, WritableSignal, signal, OnInit } from '@angular/core';
import { Need } from '../need';
import { RouterLink } from '@angular/router';
import { UserService } from '../user.service';
import { FormsModule } from '@angular/forms';
import { BasketService } from '../basket.service';


@Component({
  imports: [],
  selector: 'app-helper-tools',
  styleUrl: './helper-tools.css',
  templateUrl: './helper-tools.html',
})
export class HelperTools {
  private basketService: BasketService = inject(BasketService);
  protected userService: UserService = inject(UserService);
  protected needs : WritableSignal<Need[]> = signal<Need[]>([]);
  isEditing: boolean = false;
  protected error = signal<string | null>(null);

  getNeeds(): void{
    this.basketService.getNeeds()
      .subscribe(needs => this.needs.set(needs));
  }
}
