import { Service,inject } from '@angular/core';
import { Need } from './need'
import { Observable } from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Service()
export class CupboardService {

    private http: HttpClient = inject(HttpClient);
    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }

    getNeeds(): Observable<Need[]> {
        return this.http.get<Need[]>(`http://localhost:8080/needs`);
    }

    createNeed(name: string, cost: number, quantity: number, type: string): Observable<Need>{
        console.log(name, cost, quantity);
        return this.http.post<Need>(`http://localhost:8080/needs`, { id: 0, name, cost, quantity, type }, this.httpOptions);
    }

    deleteNeed(needName: string): Observable<void> {
        return this.http.delete<void>(`http://localhost:8080/needs/${needName}`, this.httpOptions);
    }
    
    updateNeed(need: Need): Observable<void> {
        return this.http.put<void>(`http://localhost:8080/needs/${need.id}`, need, this.httpOptions);
    }

    searchNeeds(includes: string): Observable<Need[]> {
        return this.http.get<Need[]>(`http://localhost:8080/needs/search/${encodeURIComponent(includes)}`, this.httpOptions);
    }

}
