import { Injectable, computed, signal } from '@angular/core';
import { CurrentUser } from '../models/current-user.model';
import { UserRole } from '../enums/user-role.enum';

@Injectable({
  providedIn: 'root'
})
export class AuthStateService {
  private readonly storageKey = 'ea_current_user';

  private readonly _currentUser = signal<CurrentUser | null>(this.getStoredUser());

  readonly currentUser = this._currentUser.asReadonly();
  readonly isAuthenticated = computed(() => this._currentUser() !== null);
  readonly role = computed(() => this._currentUser()?.role ?? null);

  loginAs(role: UserRole): void {
    const user = this.buildMockUser(role);
    this._currentUser.set(user);
    this.persistUser(user);
  }

  logout(): void {
    this._currentUser.set(null);

    if (typeof window !== 'undefined') {
      localStorage.removeItem(this.storageKey);
    }
  }

  switchRole(role: UserRole): void {
    const current = this._currentUser();

    if (!current) {
      this.loginAs(role);
      return;
    }

    const updatedUser: CurrentUser = {
      ...current,
      role
    };

    this._currentUser.set(updatedUser);
    this.persistUser(updatedUser);
  }

  private buildMockUser(role: UserRole): CurrentUser {
    if (role === UserRole.Admin) {
      return {
        id: 1,
        fullName: 'Admin User',
        email: 'admin@demo.com',
        role
      };
    }

    if (role === UserRole.CorporateUser) {
      return {
        id: 2,
        fullName: 'Corporate User',
        email: 'corporate@demo.com',
        role
      };
    }

    return {
      id: 3,
      fullName: 'Individual User',
      email: 'individual@demo.com',
      role
    };
  }

  private getStoredUser(): CurrentUser | null {
    if (typeof window === 'undefined') {
      return null;
    }

    const raw = localStorage.getItem(this.storageKey);

    if (!raw) {
      return null;
    }

    try {
      return JSON.parse(raw) as CurrentUser;
    } catch {
      localStorage.removeItem(this.storageKey);
      return null;
    }
  }

  private persistUser(user: CurrentUser): void {
    if (typeof window === 'undefined') {
      return;
    }

    localStorage.setItem(this.storageKey, JSON.stringify(user));
  }
}
