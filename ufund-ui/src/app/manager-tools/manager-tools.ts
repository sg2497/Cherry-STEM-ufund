import { Component, inject, signal, output } from '@angular/core';
import { CupboardService } from '../cupboard.service';
import { FormsModule } from '@angular/forms'; 
import { FormControl, Validators } from '@angular/forms';

@Component({
  imports: [FormsModule],
  selector: 'app-manager-tools',
  styleUrl: './manager-tools.css',
  templateUrl: './manager-tools.html',
})

// Handles all of the things the manager will need to do from the manager tools page
export class ManagerTools {
  private cupboardService: CupboardService = inject(CupboardService);
  protected error = signal<string | null>(null);
  selectedType = "";
  types = signal([
    {type: 'School Donations' },
    {type: 'Workshop Materials' },
    {type: 'Misc' }
  ]);

  cost = new FormControl<number | null>(null, [
  Validators.required,
  Validators.min(0),
  Validators.pattern(/^\d+(\.\d{1,2})?$/)   // whole number, or up to 2 decimals
  ]);

  needCreated = output<void>();

  /**
   * Creates a new need with the specified name, cost, quantity, and type. Error is displayed if any validation fails.
   * 
   * @param name HTMLInputElement for the need name
   * @param cost HTMLInputElement for the need cost
   * @param quantity HTMLInputElement for the need quantity
   * @param type HTMLInputElement for the need type
   * @returns void
   */
  createNeed(name: HTMLInputElement, cost:HTMLInputElement, quantity:HTMLInputElement){ 
          
      const nameString = name.value.trim();
      // const typeString = type.value.trim();

      // Convert cost and quantity to numbers
      const costNumber = Number(cost.value);
      const quantityNumber = Number(quantity.value);

      // Check if all fields are filled
      if (!nameString || !cost.value.trim() || !quantity.value.trim()) {
          this.error.set('All fields are required');
          return;
      }

      // Check if cost and quantity are valid numbers
      if (isNaN(costNumber) || isNaN(quantityNumber)) {
          this.error.set('Cost and quantity must be valid numbers');
          return;
      }

      // Check that cost has at most two decimal places
      if (!/^\d+(\.\d{1,2})?$/.test(cost.value.trim())) {
        this.error.set('Cost can have at most two decimal places');
        return;
      }
      
      // Check if cost and quantity are greater than zero
      if (costNumber <= 0 || quantityNumber <= 0) {
          this.error.set('Cost and quantity must be greater than zero');
          return;
      }

      // Check to make sure quantity is a whole number
      if (!Number.isInteger(quantityNumber)){
        this.error.set('Quantity must be an integer');
        return;
      }
      
      // If all checks pass, create the need
      this.cupboardService.createNeed(nameString, costNumber, quantityNumber, this.selectedType).subscribe({
        next: () => {

          // Clear the input fields
          name.value = '';
          cost.value = '';
          quantity.value = '';
          this.selectedType = '';

          // Clear any previous errors
          this.error.set(null); 
          this.needCreated.emit();
        },
        error: (err: any) => {
          this.error.set(err.status === 409 ? 'A need with that name already exists.' : 'Due to an unexpected error, the need could not be created.');
        }
      });
  }
}
