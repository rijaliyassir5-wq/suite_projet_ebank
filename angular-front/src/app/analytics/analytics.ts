import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AsyncPipe, DecimalPipe, JsonPipe } from '@angular/common';
import { catchError, map, of, startWith, Subject, switchMap } from 'rxjs';

export interface Dashboard {
  totalEvents: number;
  totalBalanceObserved: number;
  creditCount: number;
  totalCreditAmount: number;
  eventsByType: Record<string, number>;
  recentEvents: unknown[];
}

@Component({
  selector: 'app-analytics',
  imports: [AsyncPipe, DecimalPipe, JsonPipe],
  templateUrl: './analytics.html',
  styleUrl: './analytics.css',
})
export class Analytics {
  private http = inject(HttpClient);
  private reload = new Subject<void>();

  dashboard$ = this.reload.pipe(
    startWith(undefined),
    switchMap(() =>
      this.http.get<Dashboard>('http://localhost:9999/analytics-service/api/analytics/dashboard').pipe(
        map((dashboard) => ({ dashboard, error: null as string | null })),
        catchError(() =>
          of({
            dashboard: null,
            error: 'Impossible de charger analytics (service :8060 + gateway). Démarre aussi Kafka si activé.',
          }),
        ),
        startWith({ dashboard: null as Dashboard | null, error: null as string | null }),
      ),
    ),
  );

  refresh(): void {
    this.reload.next();
  }
}
