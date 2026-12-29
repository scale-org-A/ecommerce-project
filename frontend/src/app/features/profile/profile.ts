import { Component, OnInit, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProfileService } from '../../core/services/profile.service';
import { UserDTO } from '../../shared/models/user.model';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class Profile implements OnInit {
  private profileService = inject(ProfileService);

  user = signal<UserDTO | null>(null);
  loading = signal(false);
  saveSuccess = signal(false);

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.loading.set(true);
    this.profileService.getProfile().subscribe({
      next: (data) => {
        this.user.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  saveProfile(): void {
    if (!this.user()) return;
    this.profileService.updateProfile(this.user()!).subscribe({
      next: (data) => {
        this.user.set(data);
        this.saveSuccess.set(true);
        setTimeout(() => this.saveSuccess.set(false), 3000);
      },
      error: () => {}
    });
  }

  updateField(field: string, value: string): void {
    if (this.user()) {
      this.user.set({ ...this.user()!, [field]: value });
    }
  }

  deleteAccount(): void {
  if (!confirm('Are you sure you want to delete your account? This action cannot be undone.')) return;
  this.profileService.deleteAccount().subscribe({
    next: () => {
      localStorage.clear();
      window.location.href = '/auth/login';
    },
    error: () => {}
  });
}
}
