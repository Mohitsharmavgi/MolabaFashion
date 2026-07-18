import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CmsPage, CmsService } from '../../core/services/cms.service';
import { BreadcrumbComponent } from '../../shared/components/breadcrumb/breadcrumb.component';

@Component({
  selector: 'app-cms-page',
  standalone: true,
  imports: [CommonModule, BreadcrumbComponent],
  templateUrl: './cms-page.component.html',
  styleUrl: './cms-page.component.scss',
})
export class CmsPageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly cmsService = inject(CmsService);

  readonly page = signal<CmsPage | null>(null);
  readonly loading = signal(true);
  readonly notFound = signal(false);

  ngOnInit(): void {
    this.route.data.subscribe((data) => {
      const slug = data['slug'] as string;
      this.load(slug);
    });
  }

  private load(slug: string): void {
    this.loading.set(true);
    this.notFound.set(false);
    this.cmsService.getBySlug(slug).subscribe({
      next: (page) => {
        this.page.set(page);
        this.loading.set(false);
      },
      error: () => {
        this.notFound.set(true);
        this.loading.set(false);
      },
    });
  }
}
