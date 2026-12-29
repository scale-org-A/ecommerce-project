export interface UserDTO {
  id: number;
  email: string;
  role: 'ADMIN' | 'CORPORATE' | 'INDIVIDUAL';
  gender?: string;
  firstName?: string;
  lastName?: string;
  phone?: string;
  address?: string;
  city?: string;
  country?: string;
  createdAt: string;
}
