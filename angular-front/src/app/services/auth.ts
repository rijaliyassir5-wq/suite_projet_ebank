import { Injectable, signal, computed } from '@angular/core';

export type AppRole = 'CLIENT' | 'CONSEILLER';

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly storageKey = 'ebank.demo.role';
  readonly role = signal<AppRole>(this.readStoredRole());
  readonly isConseiller = computed(() => this.role() === 'CONSEILLER');
  readonly isClient = computed(() => this.role() === 'CLIENT' || this.role() === 'CONSEILLER');

  setRole(role: AppRole): void {
    this.role.set(role);
    localStorage.setItem(this.storageKey, role);
  }

  private readStoredRole(): AppRole {
    const value = localStorage.getItem(this.storageKey);
    return value === 'CONSEILLER' ? 'CONSEILLER' : 'CLIENT';
  }
}
