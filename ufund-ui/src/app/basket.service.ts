import { Service,inject, signal } from '@angular/core';
import { Need } from './need'
import { Observable, tap } from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';

export type Basket = Record<number, number>;

@Service()
export class BasketService {
    private http: HttpClient = inject(HttpClient);

    readonly basket = signal<Basket>({});

    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }


    getNeeds(): Observable<Basket> {
        console.log("HELP");
        return this.http.get<Basket>(`http://localhost:8080/users/basket`).pipe(
            tap(basket => this.basket.set(basket))
        );
    }

    addToBasket(id:number, amount:number): Observable<Basket> {
        console.log(id, amount);
        return this.http.put<Basket>(`http://localhost:8080/users/basket`, {id, amount}, this.httpOptions);
    }

    removeFromBasket(id:number): Observable<Basket> {
        return this.http.delete<Basket>(`http://localhost:8080/users/basket/${id}`, this.httpOptions).pipe(
            tap(basket => this.basket.set(basket))
        );
    }
    clearBasket(): Observable<Basket> {
        return this.http.delete<Basket>(`http://localhost:8080/users/basket`, this.httpOptions).pipe(
            tap(basket => this.basket.set(basket))
        );
    }





}
