export type Gender = 'MALE' | 'FEMALE' | 'OTHER' | 'UNDISCLOSED';

export interface UserProfile {
  id: number;
  firstName: string;
  lastName?: string;
  fullName: string;
  email: string;
  phone?: string;
  gender: Gender;
  dateOfBirth?: string;
  profileImageUrl?: string;
  role: string;
  emailVerified: boolean;
  phoneVerified: boolean;
  createdAt: string;
}

export interface UserProfileUpdateRequest {
  firstName: string;
  lastName?: string;
  phone?: string;
  gender?: Gender;
  dateOfBirth?: string;
  profileImageUrl?: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}
