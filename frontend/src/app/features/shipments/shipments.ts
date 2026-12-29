import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../core/services/api';
import { SafeDatePipe } from '../../core/pipes/safe-date.pipe';

interface ShipmentDTO {
  id: number;
  order?: { id: number; grandTotal?: number; status?: string };
  carrier?: string;
  trackingNumber?: string;
  modeOfShipment?: string;
  warehouseBlock?: string;
  status: string;
  shippedAt?: string;
  deliveredAt?: string;
}

@Component({
  selector: 'app-shipments',
  standalone: true,
  imports: [CommonModule, SafeDatePipe],
  templateUrl: './shipments.html',
  styleUrl: './shipments.css'
})
export class Shipments implements OnInit {
  private api = inject(ApiService);

  shipments = signal<ShipmentDTO[]>([]);
  loading = signal(false);
  error = signal(false);
  selectedShipment = signal<ShipmentDTO | null>(null);

  ngOnInit(): void {
    this.loadShipments();
  }

  loadShipments(): void {
    this.loading.set(true);
    this.error.set(false);
    this.api.get<ShipmentDTO[]>('/shipments/my').subscribe({
      next: (data) => {
        this.shipments.set(data ?? []);
        if (data?.length) this.selectedShipment.set(data[0]);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set(true);
      }
    });
  }

  selectShipment(shipment: ShipmentDTO): void {
    this.selectedShipment.set(shipment);
  }

  statusBadgeClass(status: string): string {
    const map: Record<string, string> = {
      PENDING: 'badge-warning',
      SHIPPED: 'badge-info',
      IN_TRANSIT: 'badge-info',
      DELIVERED: 'badge-success',
      CANCELLED: 'badge-danger',
    };
    return map[status] ?? 'badge-info';
  }

  getProgressWidth(status: string): string {
    const map: Record<string, string> = {
      PENDING: '20%',
      SHIPPED: '50%',
      IN_TRANSIT: '75%',
      DELIVERED: '100%',
    };
    return map[status] ?? '0%';
  }

  getSteps(shipment: ShipmentDTO): { label: string; done: boolean; date: string }[] {
    const statuses = ['PENDING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED'];
    const currentIndex = statuses.indexOf(shipment.status);
    return [
      { label: 'Order Placed', done: true, date: '' },
      { label: 'Shipped', done: currentIndex >= 1, date: shipment.shippedAt ?? '' },
      { label: 'In Transit', done: currentIndex >= 2, date: '' },
      { label: 'Delivered', done: currentIndex >= 3, date: shipment.deliveredAt ?? '' },
    ];
  }
}
