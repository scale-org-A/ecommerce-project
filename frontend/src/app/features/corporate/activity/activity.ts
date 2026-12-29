import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ProfileService } from '../../../core/services/profile.service';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

@Component({
  selector: 'app-corporate-activity',
  standalone: true,
  imports: [CommonModule, SafeDatePipe],
  templateUrl: './activity.html',
  styleUrl: './activity.css'
})
export class Activity implements OnInit {
  private profileService = inject(ProfileService);

  logs = signal<any[]>([]);
  loading = signal(false);
  error = signal(false);

  ngOnInit(): void {
    this.loadActivity();
  }

  loadActivity(): void {
    this.loading.set(true);
    this.error.set(false);
    this.profileService.getStoreActivity().subscribe({
      next: (data) => {
        this.logs.set(data ?? []);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set(true);
      }
    });
  }
}
