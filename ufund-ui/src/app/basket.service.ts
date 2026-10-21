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


    getBasket(): Observable<Basket> {
        console.log("HELP");
        return this.http.get<Basket>(`http://localhost:8080/users/basket`).pipe(
            tap(basket => this.basket.set(basket))
        );
    }

    addToBasket(needId:number, quantity:number): Observable<Basket> {
        console.log(needId, quantity);
        return this.http.put<Basket>(`http://localhost:8080/users/basket`, {needId, quantity}, this.httpOptions).pipe(
            tap(basket => this.basket.set(basket))
        );
    }

    removeFromBasket(id:number): Observable<Basket> {
        return this.http.delete<Basket>(`http://localhost:8080/users/basket/${id}`, this.httpOptions).pipe(
            tap(basket => this.basket.set(basket))
        );
    }
    checkout(): Observable<void> {
        return this.http.post<void>(`http://localhost:8080/users/checkout`, null).pipe(
            tap(() => this.basket.set({}))
        );
    }
}