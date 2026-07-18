import { CommonModule } from '@angular/common';
import { Component, Input, computed, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-rating-stars',
  standalone: true,
  imports: [CommonModule, MatIconModule],
  templateUrl: './rating-stars.component.html',
  styleUrl: './rating-stars.component.scss',
})
export class RatingStarsComponent {
  private readonly ratingSignal = signal(0);

  @Input() set rating(value: number | null | undefined) {
    this.ratingSignal.set(value ?? 0);
  }

  @Input() showValue = false;
  @Input() size: 'sm' | 'md' = 'sm';

  readonly stars = computed(() => {
    const rating = this.ratingSignal();
    return Array.from({ length: 5 }, (_, i) => {
      const diff = rating - i;
      if (diff >= 1) return 'star';
      if (diff >= 0.5) return 'star_half';
      return 'star_border';
    });
  });

  readonly ratingValue = computed(() => this.ratingSignal());
}
