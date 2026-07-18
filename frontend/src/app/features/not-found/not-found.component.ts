import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  standalone: true,
  imports: [RouterLink, MatButtonModule],
  template: `
    <div class="not-found container">
      <h1>404</h1>
      <h2>This page has wandered off the racks</h2>
      <p>The page you're looking for doesn't exist or may have been moved.</p>
      <a mat-flat-button color="primary" routerLink="/">Back to Home</a>
    </div>
  `,
  styles: [`
    .not-found {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      text-align: center;
      padding: var(--space-8) var(--space-4);
      min-height: 60vh;
    }
    h1 {
      font-size: 5rem;
      color: var(--color-primary);
      margin-bottom: 0;
    }
    h2 { margin-top: var(--space-2); }
    p { max-width: 420px; color: var(--color-text-secondary); margin-bottom: var(--space-5); }
  `],
})
export class NotFoundComponent {
}
