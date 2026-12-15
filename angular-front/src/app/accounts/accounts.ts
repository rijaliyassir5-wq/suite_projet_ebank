import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AsyncPipe, DatePipe } from '@angular/common';
import { catchError, map, of, startWith, Subject, switchMap } from 'rxjs';
import { RequestStatus } from '../model/account.model';
import type { Account, AccountListState } from '../model/account.model';
import { Loading } from '../services/loading';

@Component({
  selector: 'app-accounts',
  imports: [
    AsyncPipe,
    DatePipe
  ],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class Accounts {
  private http = inject(HttpClient);
  public loadservice = inject(Loading);
  private reloadAccounts = new Subject<void>();

  accounts$ = this.reloadAccounts.pipe(
    startWith(undefined),
    switchMap(() =>
      this.http.get<Account[]>('http://localhost:9999/ebank-service/accounts').pipe(
        map(
          (accounts): AccountListState => ({
            accounts,
            status: RequestStatus.LOADED,
          }),
        ),
        catchError((error: unknown) => {
          const status =
            error && typeof error === 'object' && 'status' in error
              ? (error as { status?: number }).status
              : undefined;
          let errorMessage = 'Impossible de charger les comptes.';
          if (status === 0 || status === undefined) {
            errorMessage =
              'Backend inaccessible. Démarre discovery + ebank-service + gateway (port 9999).';
          } else {
            errorMessage = `Impossible de charger les comptes (HTTP ${status}).`;
          }
          return of<AccountListState>({
            accounts: [],
            status: RequestStatus.ERROR,
            errorMessage,
          });
        }),

        startWith<AccountListState>({
          accounts: [],
          status: RequestStatus.LOADING,
        }),
      ),
    ),
  );

  loadAccounts(): void {
    this.reloadAccounts.next();
  }
}
