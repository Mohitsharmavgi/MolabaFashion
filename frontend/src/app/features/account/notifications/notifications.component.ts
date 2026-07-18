import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { AppNotification } from '../../../shared/models';

const TYPE_ICONS: Record<string, string> = {
  ORDER: 'local_shipping',
  OFFER: 'local_offer',
  WISHLIST: 'favorite',
  SYSTEM: 'info',
  ACCOUNT: 'account_circle',
};

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, EmptyStateComponent],
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.scss',
})
export class NotificationsComponent implements OnInit {
  private readonly notificationService = inject(NotificationService);

  readonly notifications = signal<AppNotification[]>([]);
  readonly loading = signal(true);

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.notificationService.list(0, 50).subscribe({
      next: (page) => {
        this.notifications.set(page.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  markRead(notification: AppNotification): void {
    if (notification.read) return;
    this.notificationService.markRead(notification.id).subscribe((updated) => {
      this.notifications.update((list) => list.map((n) => (n.id === updated.id ? updated : n)));
    });
  }

  markAllRead(): void {
    this.notificationService.markAllRead().subscribe(() => {
      this.notifications.update((list) => list.map((n) => ({ ...n, read: true })));
    });
  }

  iconFor(type: string): string {
    return TYPE_ICONS[type] ?? 'notifications';
  }
}
