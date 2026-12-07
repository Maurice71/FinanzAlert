import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="shell">
      <header class="topbar">
        <div class="brand">
          <span class="brand-mark font-mono">FA</span>
          <span class="brand-name font-display">FinanzAlert</span>
        </div>
        <nav>
          <a routerLink="/market-data" routerLinkActive="active">Marktdaten</a>
          <a routerLink="/watchlist" routerLinkActive="active">Watchlist</a>
          <a routerLink="/signals" routerLinkActive="active">Signal-Historie</a>
        </nav>
        <div class="status">
          <span class="status-dot"></span>
          <span class="font-mono">LIVE</span>
        </div>
      </header>
      <main>
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
  styles: [`
    .shell {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }

    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 1rem 1.5rem;
      background: var(--ink-800);
      border-top: 2px solid var(--gold);
      border-bottom: 1px solid var(--ink-700);
    }

    .brand {
      display: flex;
      align-items: center;
      gap: 0.6rem;
    }

    .brand-mark {
      background: var(--gold);
      color: var(--ink-900);
      font-weight: 700;
      padding: 0.2rem 0.5rem;
      border-radius: 4px;
    }

    .brand-name {
      font-size: 1.25rem;
      letter-spacing: 0.02em;
    }

    nav {
      display: flex;
      gap: 1.5rem;
    }

    nav a {
      color: var(--text-muted);
      text-decoration: none;
      font-size: 0.95rem;
      padding-bottom: 0.25rem;
      border-bottom: 2px solid transparent;
    }

    nav a.active {
      color: var(--text-primary);
      border-bottom-color: var(--gold);
    }

    .status {
      display: flex;
      align-items: center;
      gap: 0.4rem;
      font-size: 0.8rem;
      color: var(--buy-green);
    }

    .status-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: var(--buy-green);
      box-shadow: 0 0 6px var(--buy-green);
    }

    main {
      flex: 1;
      padding: 1.5rem;
      max-width: 1200px;
      width: 100%;
      margin: 0 auto;
    }
  `]
})
export class AppComponent {
}
