import { Component, OnInit, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ReturnService } from '../../../core/services/return.service';
import { ReturnDTO, ReturnStatus } from '../../../shared/models/return.model';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

@Component({
  selector: 'app-returns',
  standalone: true,
  imports: [FormsModule, CommonModule, SafeDatePipe],
  templateUrl: './returns.html',
  styleUrl: './returns.css'
})
export class Returns implements OnInit {
  private returnService = inject(ReturnService);

  returns = signal<ReturnDTO[]>([]);
  loading = signal(false);
  selectedStatus = '';
  showApproveModal = false;
  showRejectModal = false;
  selectedReturn: ReturnDTO | null = null;
  refundAmount = 0;
  rejectNotes = '';

  ngOnInit(): void {
    this.loadReturns();
  }

  loadReturns(): void {
    this.loading.set(true);
    this.returnService.getStoreReturns().subscribe({
      next: (data) => { this.returns.set(data ?? []); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  get filteredReturns(): ReturnDTO[] {
    if (!this.selectedStatus) return this.returns();
    return this.returns().filter(r => r.status === this.selectedStatus);
  }

  openApprove(ret: ReturnDTO): void {
    this.selectedReturn = ret;
    this.refundAmount = ret.refundAmount ?? ret.order?.grandTotal ?? 0;
    this.showApproveModal = true;
  }

  openReject(ret: ReturnDTO): void {
    this.selectedReturn = ret;
    this.rejectNotes = '';
    this.showRejectModal = true;
  }

  approveReturn(): void {
    if (!this.selectedReturn) return;
    this.returnService.approveReturn(this.selectedReturn.id, this.refundAmount).subscribe({
      next: () => { this.loadReturns(); this.showApproveModal = false; },
      error: () => {}
    });
  }

  rejectReturn(): void {
    if (!this.selectedReturn) return;
    this.returnService.rejectReturn(this.selectedReturn.id, this.rejectNotes).subscribe({
      next: () => { this.loadReturns(); this.showRejectModal = false; },
      error: () => {}
    });
  }

  statusBadgeClass(status: ReturnStatus): string {
    const map: Record<ReturnStatus, string> = {
      PENDING: 'badge-warning',
      APPROVED: 'badge-success',
      REJECTED: 'badge-danger',
      REFUNDED: 'badge-info',
    };
    return map[status] ?? 'badge-info';
  }

 orderNo(ret: ReturnDTO): string {
  return ret.orderId ? `#${ret.orderId}` : ret.order?.id ? `#${ret.order.id}` : '—';
}

customerEmail(ret: ReturnDTO): string {
  return ret.customerEmail ?? ret.order?.user?.email ?? ret.user?.email ?? '—';
}

customerName(ret: ReturnDTO): string {
  if (ret.customerFirstName || ret.customerLastName) {
    return `${ret.customerFirstName ?? ''} ${ret.customerLastName ?? ''}`.trim();
  }
  return this.customerEmail(ret);
}

  grandTotal(ret: ReturnDTO): string {
  if (ret.refundAmount != null) return `$${Number(ret.refundAmount).toFixed(2)}`;
  if (ret.order?.grandTotal != null) return `$${Number(ret.order.grandTotal).toFixed(2)}`;
  return '—';
}
}
