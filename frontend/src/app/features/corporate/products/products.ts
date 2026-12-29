import { Component, OnInit, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../../core/services/product.service';
import { ApiService } from '../../../core/services/api';
import { ProductDTO } from '../../../shared/models/product.model';
import { CategoryDTO } from '../../../shared/models/category.model';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './products.html',
  styleUrl: './products.css'
})
export class Products implements OnInit {
  private productService = inject(ProductService);
  private api = inject(ApiService);

  products = signal<ProductDTO[]>([]);
  categories = signal<CategoryDTO[]>([]);
  loading = signal(false);
  saving = signal(false);

  showAddModal = signal(false);
  showEditModal = signal(false);
  saveError = signal('');

  searchTerm = '';

  newProduct: Partial<ProductDTO> = {};
  editingProduct: Partial<ProductDTO> & { id?: number } = {};

  ngOnInit(): void {
    this.loadProducts();
    this.loadCategories();
  }

  loadProducts(): void {
    this.loading.set(true);
    this.productService.getStoreProducts().subscribe({
      next: (data) => { this.products.set(data); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  loadCategories(): void {
    this.api.get<CategoryDTO[]>('/categories').subscribe({
      next: (data) => this.categories.set(data),
      error: () => {}
    });
  }

  get filteredProducts(): ProductDTO[] {
    if (!this.searchTerm) return this.products();
    return this.products().filter(p =>
      p.name.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
      p.sku.toLowerCase().includes(this.searchTerm.toLowerCase())
    );
  }

  openAddModal(): void {
    this.newProduct = {};
    this.showAddModal.set(true);
  }

  openEditModal(product: ProductDTO): void {
    this.editingProduct = { ...product };
    this.showEditModal.set(true);
  }

  addProduct(): void {
    if (!this.newProduct.name || !this.newProduct.sku) return;
    this.saving.set(true);
    this.productService.createProduct(this.newProduct).subscribe({
      next: () => { this.loadProducts(); this.showAddModal.set(false); this.newProduct = {}; this.saving.set(false); },
      error: () => this.saving.set(false)
    });
  }

 saveEdit(): void {
  if (!this.editingProduct.id) return;
  this.saving.set(true);
  this.saveError.set('');
  const body = {
    name: this.editingProduct.name,
    description: this.editingProduct.description,
    unitPrice: this.editingProduct.unitPrice,
    stockQuantity: this.editingProduct.stockQuantity,
    isActive: this.editingProduct.isActive ?? true,
    category: this.editingProduct.categoryId ? { id: this.editingProduct.categoryId } : undefined,
    sku: this.editingProduct.sku,
  };
  this.productService.updateProduct(this.editingProduct.id, body).subscribe({
    next: () => {
      this.loadProducts();
      this.showEditModal.set(false);
      this.saving.set(false);
    },
    error: (err) => {
      this.saving.set(false);
      const msg = err?.error?.message ?? err?.error ?? '';
      this.saveError.set(typeof msg === 'string' && msg ? msg : 'Update failed. Please try again.');
    }
  });
}

  deleteProduct(id: number): void {
    if (!confirm('Are you sure you want to delete this product?')) return;
    this.productService.deleteProduct(id).subscribe({
      next: () => this.loadProducts(),
      error: () => {}
    });
  }
}
