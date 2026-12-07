import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { TradingSignal } from '../../core/models/trading-signal.model';
import { SignalService } from '../../core/services/signal.service';

@Component({
  selector: 'app-signal-history',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './signal-history.component.html',
  styleUrl: './signal-history.component.css'
})
export class SignalHistoryComponent implements OnInit {
  signals: TradingSignal[] = [];
  loading = false;
  errorMessage: string | null = null;

  constructor(private readonly signalService: SignalService) {}

  ngOnInit(): void {
    this.loading = true;
    this.signalService.findAll().subscribe({
      next: (signals) => {
        this.signals = signals;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Signal-Historie konnte nicht geladen werden.';
        this.loading = false;
      }
    });
  }

  badgeClass(type: string): string {
    return 'badge ' + type.toLowerCase();
  }
}
