import { Component } from '@angular/core';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [],
  template: `
    <div class="topbar">
      <div class="topbar-left">
        <h2>Panel</h2>
      </div>
      <div class="topbar-right">
        <button class="btn btn-secondary btn-sm" (click)="logout()">Logout</button>
      </div>
    </div>
  `
})
export class TopbarComponent {
  constructor(private authService: AuthService) {}
  logout() { this.authService.logout(); }
}