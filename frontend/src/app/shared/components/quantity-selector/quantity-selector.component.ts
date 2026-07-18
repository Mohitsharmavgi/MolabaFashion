import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-quantity-selector',
  standalone: true,
  imports: [CommonModule, MatIconModule],
  template: `
    <div class="qty-selector">
      <button type="button" (click)="decrement()" [disabled]="value <= min" aria-label="Decrease quantity">
        <mat-icon>remove</mat-icon>
      </button>
      <span class="qty-value">{{ value }}</span>
      <button type="button" (click)="increment()" [disabled]="value >= max" aria-label="Increase quantity">
        <mat-icon>add</mat-icon>
      </button>
    </div>
  `,
  styles: [`
    .qty-selector {
      display: inline-flex;
      align-items: center;
      border: 1px solid var(--color-border);
      border-radius: var(--radius-md);
      overflow: hidden;
    }
    button {
      border: none;
      background: var(--color-surface-alt);
      display: flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 32px;
      cursor: pointer;

      &:disabled { opacity: 0.4; cursor: not-allowed; }

      mat-icon { font-size: 18px; width: 18px; height: 18px; }
    }
    .qty-value {
      min-width: 36px;
      text-align: center;
      font-weight: 500;
    }
  `],
})
export class QuantitySelectorComponent {
  @Input() value = 1;
  @Input() min = 1;
  @Input() max = 10;

  @Output() readonly valueChange = new EventEmitter<number>();

  increment(): void {
    if (this.value < this.max) {
      this.valueChange.emit(this.value + 1);
    }
  }

  decrement(): void {
    if (this.value > this.min) {
      this.valueChange.emit(this.value - 1);
    }
  }
}
