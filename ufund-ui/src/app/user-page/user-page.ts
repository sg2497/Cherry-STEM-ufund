import { Component, inject, WritableSignal, signal } from '@angular/core';
import { Need } from '../need';
import { CupboardService } from '../cupboard.service';
import { RouterLink } from '@angular/router';


@Component({
  imports: [RouterLink],
  selector: 'app-user-page',
  styleUrl: './user-page.css',
  templateUrl: './user-page.html',
})
export class UserPage {
  private cupboardService: CupboardService = inject(CupboardService)
  protected needs : WritableSignal<Need[]> = signal<Need[]>([]);


  getNeeds(): void{
    this.cupboardService.getNeeds()
      .subscribe(needs => this.needs.set(needs));
  }

  

}
