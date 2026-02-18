export type TransformedData = Record<string, string>;

export interface HealthStatus {
  status: 'UP';
  database: 'connected' | 'disconnected';
  error?: string;
}