import { CommonModule } from '@angular/common';
import { Component, Input, OnChanges, OnDestroy, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { Banner } from '../../models';

@Component({
  selector: 'app-hero-slider',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule],
  templateUrl: './hero-slider.component.html',
  styleUrl: './hero-slider.component.scss',
})
export class HeroSliderComponent implements OnChanges, OnDestroy {
  @Input() banners: Banner[] = [];
  @Input() autoPlayMs = 5000;

  readonly activeIndex = signal(0);
  private timer?: ReturnType<typeof setInterval>;

  ngOnChanges(): void {
    this.restartAutoPlay();
  }

  ngOnDestroy(): void {
    this.stopAutoPlay();
  }

  goTo(index: number): void {
    this.activeIndex.set(index);
    this.restartAutoPlay();
  }

  next(): void {
    if (!this.banners.length) return;
    this.activeIndex.set((this.activeIndex() + 1) % this.banners.length);
  }

  previous(): void {
    if (!this.banners.length) return;
    this.activeIndex.set((this.activeIndex() - 1 + this.banners.length) % this.banners.length);
  }

  private restartAutoPlay(): void {
    this.stopAutoPlay();
    if (this.banners.length > 1) {
      this.timer = setInterval(() => this.next(), this.autoPlayMs);
    }
  }

  private stopAutoPlay(): void {
    if (this.timer) {
      clearInterval(this.timer);
    }
  }
}
