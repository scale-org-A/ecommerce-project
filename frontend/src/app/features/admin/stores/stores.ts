import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminService } from '../../../core/services/admin.service';
import { StoreDTO } from '../../../shared/models/store.model';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';
@Component({
  selector: 'app-stores',
  standalone: true,
  imports: [CommonModule, SafeDatePipe],
  templateUrl: './stores.html',
  styleUrl: './stores.css'
})
export class Stores implements OnInit {
  private adminService = inject(AdminService);

  stores = signal<StoreDTO[]>([]);
  loading = signal(false);

  ngOnInit(): void {
    this.loadStores();
  }

  loadStores(): void {
    this.loading.set(true);
    this.adminService.getAllStores().subscribe({
      next: (data) => {
        this.stores.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  updateStatus(id: number, status: string): void {
    this.adminService.updateStoreStatus(id, status).subscribe({
      next: () => this.loadStores(),
      error: () => {}
    });
  }
}
