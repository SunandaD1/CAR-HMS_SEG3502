import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { BehaviorSubject, switchMap, tap } from 'rxjs';

export interface AuthenticatedUser {
  userId: string;
  email: string;
  roles: string[];
}

interface CsrfResponse {
  token: string;
  headerName: string;
  parameterName: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private http = inject(HttpClient);
  private api = '/api/auth';

  private userSubject =
    new BehaviorSubject<AuthenticatedUser | null>(null);

  readonly user$ = this.userSubject.asObservable();

  get currentUser(): AuthenticatedUser | null {
    return this.userSubject.value;
  }

  getCsrf() {
    return this.http.get<CsrfResponse>(
      `${this.api}/csrf`
    );
  }

  login(email: string, password: string) {
    const body = new HttpParams()
      .set('email', email)
      .set('password', password);

    return this.getCsrf().pipe(
      switchMap(csrf =>
        this.http.post(`${this.api}/login`, body, {
          headers: new HttpHeaders()
            .set(csrf.headerName, csrf.token),
          responseType: 'text'
        })
      ),
      switchMap(() => this.loadCurrentUser())
    );
  }

  loadCurrentUser() {
    return this.http.get<AuthenticatedUser>(
      `${this.api}/me`
    ).pipe(
      tap(user => this.userSubject.next(user))
    );
  }

  logout() {
    return this.getCsrf().pipe(
      switchMap(csrf =>
        this.http.post(`${this.api}/logout`, null, {
          headers: new HttpHeaders()
            .set(csrf.headerName, csrf.token),
          responseType: 'text'
        })
      ),
      tap(() => this.userSubject.next(null))
    );
  }

  hasRole(role: string): boolean {
    return this.currentUser?.roles.includes(
      `ROLE_${role}`
    ) ?? false;
  }
}

