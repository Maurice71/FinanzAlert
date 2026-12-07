import { CommonModule } from '@angular/common';
import { AfterViewInit, Component, ElementRef, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ColorType, createChart, IChartApi, ISeriesApi } from 'lightweight-charts';
import { MarketDataService } from '../../core/services/market-data.service';
import { Candle, Quote } from '../../core/models/market-data.model';

@Component({
  selector: 'app-market-data',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './market-data.component.html',
  styleUrl: './market-data.component.css'
})
export class MarketDataComponent implements AfterViewInit {
  @ViewChild('chartContainer') chartContainer!: ElementRef<HTMLDivElement>;

  symbolInput = 'AAPL';
  quote: Quote | null = null;
  loading = false;
  errorMessage: string | null = null;

  private chart: IChartApi | null = null;
  private series: ISeriesApi<'Candlestick'> | null = null;

  constructor(private readonly marketDataService: MarketDataService) {}

  ngAfterViewInit(): void {
    this.chart = createChart(this.chartContainer.nativeElement, {
      layout: {
        background: { type: ColorType.Solid, color: '#161e2b' },
        textColor: '#8a93a6'
      },
      grid: {
        vertLines: { color: '#1d2635' },
        horzLines: { color: '#1d2635' }
      },
      width: this.chartContainer.nativeElement.clientWidth,
      height: 380
    });

    this.series = this.chart.addCandlestickSeries({
      upColor: '#3fae6a',
      downColor: '#c24b4b',
      borderVisible: false,
      wickUpColor: '#3fae6a',
      wickDownColor: '#c24b4b'
    });

    this.search();
  }

  search(): void {
    if (!this.symbolInput.trim()) {
      return;
    }
    const symbol = this.symbolInput.trim().toUpperCase();
    this.loading = true;
    this.errorMessage = null;

    this.marketDataService.getQuote(symbol).subscribe({
      next: (quote) => {
        this.quote = quote;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Kursdaten konnten nicht geladen werden.';
        this.loading = false;
      }
    });

    const to = new Date();
    const from = new Date();
    from.setDate(from.getDate() - 60);

    this.marketDataService
      .getCandles(symbol, this.toIsoDate(from), this.toIsoDate(to))
      .subscribe({
        next: (candles) => this.renderCandles(candles),
        error: () => {
          this.errorMessage = 'Kursverlauf konnte nicht geladen werden.';
        }
      });
  }

  private renderCandles(candles: Candle[]): void {
    if (!this.series) {
      return;
    }
    const data = candles
      .slice()
      .sort((a, b) => a.date.localeCompare(b.date))
      .map((c) => ({
        time: c.date,
        open: c.open,
        high: c.high,
        low: c.low,
        close: c.close
      }));
    this.series.setData(data);
    this.chart?.timeScale().fitContent();
  }

  private toIsoDate(date: Date): string {
    return date.toISOString().substring(0, 10);
  }
}
