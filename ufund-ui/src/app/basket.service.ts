import { Service,inject } from '@angular/core';
import { Need } from './need'
import { Observable } from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Service()
export class BasketService {
    private http: HttpClient = inject(HttpClient);
    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }


    getNeeds(): Observable<Need[]> {
        console.log("HELP");
        return this.http.get<Need[]>(`http://localhost:8080/users/basket`);
    }

    addToBasket(id:number, amount:number): Observable<Need> {
        console.log(id, amount);
        return this.http.post<Need>(`http://localhost:8080/users/basket`, {id, amount}, this.httpOptions);
    }

}
