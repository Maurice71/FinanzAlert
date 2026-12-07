export type SignalType = 'BUY' | 'SELL' | 'HOLD';

export interface TradingSignal {
  id: number;
  symbol: string;
  type: SignalType;
  confidence: number;
  reasoning: string;
  riskFlags: string[];
  generatedAt: string;
}

export interface WatchlistItem {
  id: number;
  symbol: string;
  active: boolean;
  addedAt: string;
  isin: string | null;
  wkn: string | null;
}
