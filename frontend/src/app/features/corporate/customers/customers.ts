import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ApiService } from '../../../core/services/api';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

interface CustomerDTO {
  userId: number;
  firstName: string;
  lastName: string;
  email: string;
  totalOrders: number;
  totalSpent: number;
  lastOrderDate: string;
}

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [FormsModule, DatePipe, SafeDatePipe],
  templateUrl: './customers.html',
  styleUrl: './customers.css'
})
export class Customers implements OnInit {
  customers = signal<CustomerDTO[]>([]);
  loading = signal(false);
  searchTerm = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading.set(true);
    this.api.get<CustomerDTO[]>('/profile/store/customers').subscribe({
      next: (data) => { this.customers.set(data); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  get filteredCustomers(): CustomerDTO[] {
    if (!this.searchTerm) return this.customers();
    const term = this.searchTerm.toLowerCase();
    return this.customers().filter(c =>
      c.firstName?.toLowerCase().includes(term) ||
      c.lastName?.toLowerCase().includes(term) ||
      c.email?.toLowerCase().includes(term)
    );
  }
}
