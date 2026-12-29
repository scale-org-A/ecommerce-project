import { UserRole } from '../enums/user-role.enum';

export interface CurrentUser {
  id: number;
  fullName: string;
  email: string;
  role: UserRole;
}