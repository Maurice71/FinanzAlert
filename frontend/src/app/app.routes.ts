import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'market-data' },
  {
    path: 'market-data',
    loadComponent: () =>
      import('./features/market-data/market-data.component').then((m) => m.MarketDataComponent)
  },
  {
    path: 'watchlist',
    loadComponent: () =>
      import('./features/watchlist/watchlist.component').then((m) => m.WatchlistComponent)
  },
  {
    path: 'signals',
    loadComponent: () =>
      import('./features/signal-history/signal-history.component').then((m) => m.SignalHistoryComponent)
  }
];
