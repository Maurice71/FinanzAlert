import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { WatchlistItem } from '../models/trading-signal.model';

export interface AddWatchlistItemRequest {
  symbol: string;
  isin?: string;
  wkn?: string;
}

@Injectable({ providedIn: 'root' })
export class WatchlistService {
  private readonly baseUrl = `${environment.apiBaseUrl}/watchlist`;

  constructor(private readonly http: HttpClient) {}

  findAll(): Observable<WatchlistItem[]> {
    return this.http.get<WatchlistItem[]>(this.baseUrl);
  }

  add(request: AddWatchlistItemRequest): Observable<WatchlistItem> {
    return this.http.post<WatchlistItem>(this.baseUrl, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
