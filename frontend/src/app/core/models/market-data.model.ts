export interface Quote {
  symbol: string;
  current: number;
  previousClose: number;
  dayHigh: number;
  dayLow: number;
  changePercent: number;
  fetchedAt: string;
}

export interface Candle {
  date: string;
  open: number;
  high: number;
  low: number;
  close: number;
  volume: number;
}
