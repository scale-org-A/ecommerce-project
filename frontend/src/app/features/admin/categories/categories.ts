import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/services/api';
import { CategoryDTO } from '../../../shared/models/category.model';

@Component({
  selector: 'app-categories',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './categories.html',
  styleUrl: './categories.css'
})
export class Categories {
  private api: ApiService;

  categories = signal<CategoryDTO[]>([]);

  showAddModal = signal(false);
  newCategoryName = '';
  newCategorySlug = '';

  constructor(api: ApiService) {
    this.api = api;
    this.loadCategories();
  }

  loadCategories(): void {
    this.api.get<CategoryDTO[]>('/categories').subscribe({
      next: (data) => this.categories.set(data),
      error: () => {}
    });
  }

  addCategory(): void {
    if (!this.newCategoryName.trim()) return;
    const name = this.newCategoryName.trim();
    const slug =
      (this.newCategorySlug || this.newCategoryName).trim().toLowerCase().replace(/\s+/g, '-') ||
      name.toLowerCase().replace(/\s+/g, '-');
    /** Backend: POST /api/categories?name=&slug=&parentId= (query params, JSON gövde kullanılmaz) */
    this.api.post<unknown>('/categories', {}, { name, slug }).subscribe({
      next: () => {
        this.loadCategories();
        this.showAddModal.set(false);
        this.newCategoryName = '';
        this.newCategorySlug = '';
      },
      error: () => {}
    });
  }

  deleteCategory(id: number): void {
    this.api.delete<any>(`/categories/${id}`).subscribe({
      next: () => this.loadCategories(),
      error: () => {
        this.categories.update(cats => cats.filter(c => c.id !== id));
      }
    });
  }
}
