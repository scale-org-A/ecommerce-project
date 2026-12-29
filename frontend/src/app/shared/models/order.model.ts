export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

/** Backend `OrderItemDTO` */
export interface OrderItemDTO {
  id: number;
  productId: number;
  productName: string;
  productSku: string;
  quantity: number;
  unitPriceSnapshot: number;
  totalPrice: number;
}

/** Backend `OrderDTO` */
export interface OrderDTO {
  id: number;
  userId: number;
  userEmail: string;
  storeId: number;
  storeName: string;
  status: OrderStatus;
  grandTotal: number;
  paymentMethod: string;
  items?: OrderItemDTO[];
  createdAt: string;
}
