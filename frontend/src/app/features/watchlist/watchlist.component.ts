import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { WatchlistItem } from '../../core/models/trading-signal.model';
import { WatchlistService } from '../../core/services/watchlist.service';

@Component({
  selector: 'app-watchlist',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './watchlist.component.html',
  styleUrl: './watchlist.component.css'
})
export class WatchlistComponent implements OnInit {
  items: WatchlistItem[] = [];
  loading = false;
  errorMessage: string | null = null;

  newSymbol = '';
  newIsin = '';
  newWkn = '';

  constructor(private readonly watchlistService: WatchlistService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.watchlistService.findAll().subscribe({
      next: (items) => {
        this.items = items;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Watchlist konnte nicht geladen werden.';
        this.loading = false;
      }
    });
  }

  add(): void {
    if (!this.newSymbol.trim()) {
      return;
    }
    this.watchlistService
      .add({
        symbol: this.newSymbol.trim().toUpperCase(),
        isin: this.newIsin.trim() || undefined,
        wkn: this.newWkn.trim() || undefined
      })
      .subscribe({
        next: () => {
          this.newSymbol = '';
          this.newIsin = '';
          this.newWkn = '';
          this.load();
        },
        error: () => {
          this.errorMessage = 'Eintrag konnte nicht hinzugefuegt werden. ISIN/WKN-Format pruefen.';
        }
      });
  }

  remove(id: number): void {
    this.watchlistService.delete(id).subscribe({
      next: () => this.load(),
      error: () => {
        this.errorMessage = 'Eintrag konnte nicht entfernt werden.';
      }
    });
  }
}
