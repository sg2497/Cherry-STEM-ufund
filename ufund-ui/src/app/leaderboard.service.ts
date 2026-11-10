import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { User } from './user';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Service()
export class LeaderboardService {

    private http: HttpClient = inject(HttpClient);
    private httpOptions = {
        headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    }



    getUsers(): Observable<User[]> {
        return this.http.get<User[]>(`http://localhost:8080/leaderboard`);
    }
}
