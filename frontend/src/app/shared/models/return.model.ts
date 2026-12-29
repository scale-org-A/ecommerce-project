export type ReturnStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'REFUNDED';

export interface ReturnDTO {
  id: number;

  // Nested yapı
  order?: {
    id: number;
    grandTotal?: number;
    createdAt?: string;
    status?: string;
    user?: { id: number; email?: string };
  };
  user?: { id: number; email?: string };

  // Flat yapı (backend'in döndürdüğü alternatif alanlar)
  orderId?: number;
  customerFirstName?: string;
  customerLastName?: string;
  customerEmail?: string;

  reason: string;
  status: ReturnStatus;
  refundAmount?: number | null;
  notes?: string | null;
  requestedAt: string;
  resolvedAt?: string | null;
}
