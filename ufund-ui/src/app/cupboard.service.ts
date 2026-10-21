import { Service,inject } from '@angular/core';
import { Need } from './need'
import { Observable } from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Service()

// This service handles sending http request to modify the cupboard of needs 
export class CupboardService {

    // HTTP request things
    private http: HttpClient = inject(HttpClient);
    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }


    /**
     * Gets all the needs from the cupboard
     * @returns an observable with the list of needs
     */
    getNeeds(): Observable<Need[]> {
        return this.http.get<Need[]>(`http://localhost:8080/needs`);
    }

    /**
     * Creates a new need in the cupboard, will automatically assign an id to the new need in the API
     * @param name the name of the new need
     * @param cost the cost of the new need (>0)
     * @param quantity the amount needed of the new need (>0)
     * @param type the type of need (for example technology)
     * @returns an observable with the created need
     */
    createNeed(name: string, cost: number, quantity: number, type: string): Observable<Need>{
        console.log(name, cost, quantity);
        return this.http.post<Need>(`http://localhost:8080/needs`, { id: 0, name, cost, quantity, type }, this.httpOptions);
    }

    /**
     * deletes a need from the cupboard by name
     * @param needName the name of the need to delete
     * @returns an observable that completes when the deletion is finished
     */
    deleteNeed(needName: string): Observable<void> {
        return this.http.delete<void>(`http://localhost:8080/needs/${needName}`, this.httpOptions);
    }
    
    /**
     * Updates a need in the cupboard by the need's id
     * @param need the need with updated information
     * @returns an observable that completes when the update is finished
     */
    updateNeed(need: Need): Observable<void> {
        return this.http.put<void>(`http://localhost:8080/needs/${need.id}`, need, this.httpOptions);
    }


    /**
     * Searches for all needs that contain a string
     * @param includes string to search for in the need names
     * @returns an observable with the list of matching needs
     */
    searchNeeds(includes: string): Observable<Need[]> {
        return this.http.get<Need[]>(`http://localhost:8080/needs/search/${encodeURIComponent(includes)}`, this.httpOptions);
    }

}
