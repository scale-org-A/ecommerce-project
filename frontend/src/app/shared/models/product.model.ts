export interface ProductDTO {
  id: number;
  sku: string;
  name: string;
  description: string;
  unitPrice: number;
  stockQuantity: number;
  isActive?: boolean | null;
  storeId: number;
  storeName: string;
  categoryId?: number | null;
  categoryName?: string | null;
  createdAt: string;
}
