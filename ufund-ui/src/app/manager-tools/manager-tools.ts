import { Component, inject } from '@angular/core';
import { CupboardService } from '../cupboard.service';


@Component({
  imports: [],
  selector: 'app-manager-tools',
  styleUrl: './manager-tools.css',
  templateUrl: './manager-tools.html',
})
export class ManagerTools {
  private cupboardService: CupboardService = inject(CupboardService);

  createNeed(name: string, cost:string, quantity:string, type:string){      
      this.cupboardService.createNeeds(name, +cost , +quantity, type);
  }
}
