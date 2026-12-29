/** Backend `ReviewDTO` (Jackson) — düz alanlar */
export interface ReviewDTO {
  id: number;
  userId: number;
  userEmail: string;
  userFirstName?: string;
  userLastName?: string;
  productId: number;
  productName: string;
  starRating: number;
  reviewText: string;
  helpfulVotes: number;
  isApproved: boolean;
  createdAt: string;
}

