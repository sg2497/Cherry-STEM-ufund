export interface Need {
    id: number;
    name: string;
    cost: number;
    quantity: number;
    currentQuantity: number;
    type: string;
    editing: boolean;
}