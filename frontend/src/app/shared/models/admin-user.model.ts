export interface AdminUserSummary {
  id: number;
  fullName: string;
  email: string;
  phone?: string;
  role: string;
  active: boolean;
  emailVerified: boolean;
  phoneVerified: boolean;
  lastLoginAt?: string;
  createdAt: string;
}

export interface AdminUserUpdateRequest {
  roleName?: string;
  active?: boolean;
}

export interface PermissionEntry {
  id: number;
  name: string;
  module: string;
  description?: string;
}

export interface RoleEntry {
  id: number;
  name: string;
  description?: string;
  permissions: PermissionEntry[];
}

export interface RoleUpdateRequest {
  name: string;
  description?: string;
  permissionIds: number[];
}
