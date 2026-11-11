import { Service,inject, signal } from '@angular/core';
import { Need } from './need'
import { Observable, tap } from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';

export type Basket = Record<number, number>;

@Service()
// This service handles the HTTP request for the funding basket of the current helper
export class BasketService {
    // A signal to hold the current basket
    readonly basket = signal<Basket>({});

    // HTTP request things
    private http: HttpClient = inject(HttpClient)
    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }


    /**
     * Gets the entire basket for the current user 
     * @returns an observable with the basket, which is a record of need ids to quantities
     */
    getBasket(): Observable<Basket> {
        return this.http.get<Basket>(`http://localhost:8080/users/basket`).pipe(
            tap(basket => this.basket.set(basket))
        );
    }

    /**
     * Adds a need to the current user's funding basket
     * @param needId the id of the need to add to the basket
     * @param quantity the amount of the need to add to the basket
     * @returns an observable with the updated basket, which is a record of need ids to quantities
     */
    addToBasket(needId:number, quantity:number): Observable<Basket> {
        console.log(needId, quantity);
        return this.http.put<Basket>(`http://localhost:8080/users/basket`, {needId, quantity}, this.httpOptions).pipe(
            tap(basket => this.basket.set(basket))
        );
    }

    /**
     * Removes a need from the current user's funding basket
     * @param id the id of the need to remove from the basket
     * @returns an observable with the updated basket, which is a record of need ids to quantities
     */
    removeFromBasket(id:number): Observable<Basket> {
        return this.http.delete<Basket>(`http://localhost:8080/users/basket/${id}`, this.httpOptions).pipe(
            tap(basket => this.basket.set(basket))
        );
    }

    /**
     * Checks out the current user's funding basket, removing those needs from the cupboard 
     * @returns an observable that completes when the checkout is finished
     */
    checkout(anonymous: boolean): Observable<void> {
        console.log("Checking out basket with anonymous =", anonymous);
        return this.http.post<void>(`http://localhost:8080/users/checkout`, { anonymous }).pipe(
            tap(() => this.basket.set({}))
        );
    }
}