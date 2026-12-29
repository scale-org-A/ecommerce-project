import { Component, OnInit, OnDestroy, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { WebSocketService } from '../../../core/services/websocket.service';
import { ApiService } from '../../../core/services/api';
import { Subscription } from 'rxjs';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

@Component({
  selector: 'app-audit-log',
  standalone: true,
  imports: [CommonModule, FormsModule, SafeDatePipe],
  templateUrl: './audit-log.html',
  styleUrl: './audit-log.css'
})
export class AuditLog implements OnInit, OnDestroy {
  private wsService = inject(WebSocketService);
  private api = inject(ApiService);

  logs = signal<any[]>([]);
  liveEvents = signal<any[]>([]);
  loading = signal(false);
  selectedRole = '';
  private subscription: Subscription | null = null;

  ngOnInit(): void {
    this.loadLogs();
    this.wsService.connect();
    this.subscription = this.wsService.activity$.subscribe(event => {
      this.liveEvents.update(events => [event, ...events].slice(0, 50));
    });
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
    this.wsService.disconnect();
  }

  loadLogs(): void {
    this.loading.set(true);
    const endpoint = this.selectedRole
      ? `/admin/audit-logs/${this.selectedRole}`
      : '/admin/audit-logs';
    this.api.get<any[]>(endpoint).subscribe({
      next: (data) => {
        this.logs.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
