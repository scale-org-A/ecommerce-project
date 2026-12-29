import { Component, OnInit, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AdminService } from '../../../core/services/admin.service';
import { UserDTO } from '../../../shared/models/user.model';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [FormsModule, CommonModule, SafeDatePipe],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class Users implements OnInit {
  private adminService = inject(AdminService);
  private readonly hiddenUserEmails = new Set(['test@test.com', 'pgtest@test.com']);

  users = signal<UserDTO[]>([]);
  loading = signal(false);
  searchTerm = '';

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading.set(true);
    this.adminService.getAllUsers().subscribe({
      next: (data) => {
        const visibleUsers = (data ?? []).filter((user) => {
          const normalizedEmail = user.email.replace('[SUSPENDED]', '').trim().toLowerCase();
          return !this.hiddenUserEmails.has(normalizedEmail);
        });
        this.users.set(visibleUsers);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  get filteredUsers(): UserDTO[] {
    if (!this.searchTerm) return this.users();
    return this.users().filter(u =>
      u.email.toLowerCase().includes(this.searchTerm.toLowerCase())
    );
  }

  isSuspended(user: UserDTO): boolean {
    return user.email.startsWith('[SUSPENDED]');
  }

  suspendUser(id: number): void {
    this.adminService.suspendUser(id).subscribe({
      next: () => this.loadUsers(),
      error: () => {}
    });
  }

  activateUser(id: number): void {
    this.adminService.activateUser(id).subscribe({
      next: () => this.loadUsers(),
      error: () => {}
    });
  }
}
