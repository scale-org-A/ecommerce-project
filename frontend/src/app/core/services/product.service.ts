import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { ProductDTO } from '../../shared/models/product.model';

export interface ProductSearchParams {
  search?: string;
  categoryId?: number;
  minPrice?: number;
  maxPrice?: number;
  storeId?: number;
  minRating?: number;
  sortBy?: string;
}

@Injectable({ providedIn: 'root' })
export class ProductService {
  constructor(private api: ApiService) {}

  // GET /api/products — tüm aktif ürünler
  getAllProducts(): Observable<ProductDTO[]> {
    return this.api.get<ProductDTO[]>('/products');
  }

  // GET /api/products/{id}
  getProduct(id: number): Observable<ProductDTO> {
    return this.api.get<ProductDTO>(`/products/${id}`);
  }

  // GET /api/products/search
  searchProducts(params: ProductSearchParams): Observable<ProductDTO[]> {
    const q: Record<string, string> = {};
    if (params.search != null && params.search !== '') q['search'] = params.search;
    if (params.categoryId != null) q['categoryId'] = String(params.categoryId);
    if (params.minPrice != null) q['minPrice'] = String(params.minPrice);
    if (params.maxPrice != null) q['maxPrice'] = String(params.maxPrice);
    if (params.storeId != null) q['storeId'] = String(params.storeId);
    if (params.minRating != null) q['minRating'] = String(params.minRating);
    if (params.sortBy != null && params.sortBy !== '') q['sortBy'] = params.sortBy;
    return this.api.get<ProductDTO[]>('/products/search', q);
  }

  // GET /api/products/low-stock?threshold=
  getLowStockProducts(threshold = 10): Observable<ProductDTO[]> {
    return this.api.get<ProductDTO[]>('/products/low-stock', { threshold: String(threshold) });
  }

  // GET /api/products/store — corporate kendi mağazasının ürünleri
  getStoreProducts(): Observable<ProductDTO[]> {
    return this.api.get<ProductDTO[]>('/products/store');
  }

  // POST /api/products — CORPORATE
  createProduct(product: Partial<ProductDTO>): Observable<ProductDTO> {
    return this.api.post<ProductDTO>('/products', product);
  }

  // PUT /api/products/{id} — CORPORATE
  updateProduct(id: number, product: Partial<ProductDTO>): Observable<ProductDTO> {
    return this.api.put<ProductDTO>(`/products/${id}`, product);
  }

  // DELETE /api/products/{id}
  deleteProduct(id: number): Observable<void> {
    return this.api.delete<void>(`/products/${id}`);
  }
}