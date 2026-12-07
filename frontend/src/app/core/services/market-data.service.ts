import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Candle, Quote } from '../models/market-data.model';

@Injectable({ providedIn: 'root' })
export class MarketDataService {
  private readonly baseUrl = `${environment.apiBaseUrl}/market-data`;

  constructor(private readonly http: HttpClient) {}

  getQuote(symbol: string): Observable<Quote> {
    return this.http.get<Quote>(`${this.baseUrl}/${symbol}/quote`);
  }

  getCandles(symbol: string, from: string, to: string): Observable<Candle[]> {
    return this.http.get<Candle[]>(`${this.baseUrl}/${symbol}/candles`, {
      params: { from, to }
    });
  }
}
