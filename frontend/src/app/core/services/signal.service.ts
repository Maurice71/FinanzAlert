import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { TradingSignal } from '../models/trading-signal.model';

@Injectable({ providedIn: 'root' })
export class SignalService {
  private readonly baseUrl = `${environment.apiBaseUrl}/signals`;

  constructor(private readonly http: HttpClient) {}

  findAll(): Observable<TradingSignal[]> {
    return this.http.get<TradingSignal[]>(this.baseUrl);
  }
}
