import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, map, of, startWith, Subject, switchMap } from 'rxjs';
import { Auth } from '../services/auth';

export interface Credit {
  id: number;
  customerId: number;
  amount: number;
  interestRate: number;
  durationMonths: number;
  status: string;
  type: string;
  createdAt: string;
}

@Component({
  selector: 'app-credits',
  imports: [AsyncPipe, DatePipe, DecimalPipe, FormsModule],
  templateUrl: './credits.html',
  styleUrl: './credits.css',
})
export class Credits {
  private http = inject(HttpClient);
  readonly auth = inject(Auth);
  private reload = new Subject<void>();

  form = {
    customerId: 1,
    amount: 10000,
    interestRate: 4.5,
    durationMonths: 24,
    type: 'PERSONNEL',
  };

  credits$ = this.reload.pipe(
    startWith(undefined),
    switchMap(() =>
      this.http.get<Credit[]>('http://localhost:9999/credit-service/credits').pipe(
        map((credits) => ({ credits, error: null as string | null })),
        catchError(() => of({ credits: [] as Credit[], error: 'Impossible de charger les crédits (service :8059 + gateway).' })),
        startWith({ credits: [] as Credit[], error: null as string | null }),
      ),
    ),
  );

  /** Why the last request, approval or rejection was refused. */
  readonly actionError = signal<string | null>(null);

  private readonly afterAction = {
    next: () => {
      this.actionError.set(null);
      this.refresh();
    },
    error: (error: HttpErrorResponse) =>
      this.actionError.set(error.error?.detail ?? "L'opération a échoué. Réessayez."),
  };

  refresh(): void {
    this.reload.next();
  }

  requestCredit(): void {
    this.http.post<Credit>('http://localhost:9999/credit-service/credits', this.form).subscribe(this.afterAction);
  }

  approve(id: number): void {
    this.http.put(`http://localhost:9999/credit-service/credits/${id}/approve`, {}).subscribe(this.afterAction);
  }

  reject(id: number): void {
    this.http.put(`http://localhost:9999/credit-service/credits/${id}/reject`, {}).subscribe(this.afterAction);
  }
}
