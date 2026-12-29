import { UserRole } from '../enums/user-role.enum';

export interface NavItem {
  label: string;
  icon: string;
  route: string;
  roles: UserRole[];
}
