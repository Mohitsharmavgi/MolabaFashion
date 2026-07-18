export interface AppNotification {
  id: number;
  title: string;
  message: string;
  type: string;
  read: boolean;
  referenceType?: string;
  referenceId?: number;
  createdAt: string;
}
