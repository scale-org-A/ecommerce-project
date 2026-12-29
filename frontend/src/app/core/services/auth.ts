import { Injectable, signal, computed } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient, HttpParams } from '@angular/common/http';
import { StorageService } from './storage';
import { AuthResponse, LoginRequest, RegisterRequest } from '../../shared/models/auth.model';
import { tap, timeout } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/api/auth';
  private _currentUser = signal<AuthResponse | null>(null);

  isAuthenticated = computed(() => !!this._currentUser());
  currentUser = computed(() => this._currentUser());
  userRole = computed(() => this._currentUser()?.role ?? null);

  constructor(
    private http: HttpClient,
    private storage: StorageService,
    private router: Router
  ) {
    const token = this.storage.getToken();
    const user = this.storage.getUser() as AuthResponse;
    if (token && user) {
      this._currentUser.set(user);
    }
  }

  login(request: LoginRequest) {
  return this.http.post<AuthResponse>(`${this.apiUrl}/login`, request).pipe(
    timeout(5000),
    tap(response => {
      this.storage.setToken(response.token);
      this.storage.setUser(response);
      this._currentUser.set(response);
    })
  );
}

  register(request: RegisterRequest) {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, request).pipe(
      tap({
        next: (response) => {
          this.storage.setToken(response.token);
          this.storage.setUser(response);
          this._currentUser.set(response);
        },
      })
    );
  }

  /** POST /api/auth/refresh?refreshToken= */
  refreshWithToken(refreshToken: string) {
    const params = new HttpParams().set('refreshToken', refreshToken);
    return this.http.post<AuthResponse>(`${this.apiUrl}/refresh`, {}, { params }).pipe(
      tap(response => {
        this.storage.setToken(response.token);
        this.storage.setUser(response);
        this._currentUser.set(response);
      })
    );
  }

  logout(): void {
    this.storage.clear();
    this._currentUser.set(null);
    this.router.navigate(['/auth/login']);
  }

  isAdmin(): boolean {
    return this.userRole() === 'ADMIN';
  }

  isCorporate(): boolean {
    return this.userRole() === 'CORPORATE';
  }

  isIndividual(): boolean {
    return this.userRole() === 'INDIVIDUAL';
  }

  getDisplayName(): string {
    const user = this._currentUser();
    if (user?.firstName) return `${user.firstName} ${user.lastName ?? ''}`.trim();
    return user?.email ?? 'User';
  }
}
