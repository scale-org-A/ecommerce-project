export interface CartItemDTO {
  id: number;
  productId: number;
  /** Ürünün ait olduğu mağaza (checkout / ödeme intent için) */
  storeId: number;
  productName: string;
  productSku: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface CartDTO {
  id: number;
  userId: number;
  items: CartItemDTO[];
  grandTotal: number;
}
