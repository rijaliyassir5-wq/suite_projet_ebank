import { Injectable, computed, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../environments/environment';

export type AppRole = 'CLIENT' | 'CONSEILLER';

/**
 * Who is using the site. In secured mode the user and role come from Keycloak;
 * in demo mode the role is picked in the navigation bar.
 */
@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly storageKey = 'ebank.demo.role';
  private readonly keycloak = environment.keycloak ? new Keycloak(environment.keycloak) : null;

  readonly secured = this.keycloak !== null;
  readonly role = signal<AppRole>(this.secured ? 'CLIENT' : this.readStoredRole());
  readonly username = signal<string | null>(null);
  readonly isConseiller = computed(() => this.role() === 'CONSEILLER');
  /** The gateway only lets advisers use the assistant. */
  readonly canUseAssistant = computed(() => !this.secured || this.isConseiller());

  /** Runs before the site is displayed: sends the visitor to the login page if needed. */
  async init(): Promise<void> {
    if (!this.keycloak) {
      return;
    }
    await this.keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
    this.role.set(this.keycloak.hasRealmRole('CONSEILLER') ? 'CONSEILLER' : 'CLIENT');
    this.username.set(this.keycloak.tokenParsed?.['preferred_username'] ?? null);
  }

  /** A valid access token, renewed if it is about to expire. Null in demo mode. */
  async token(): Promise<string | null> {
    if (!this.keycloak) {
      return null;
    }
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token ?? null;
  }

  logout(): void {
    void this.keycloak?.logout({ redirectUri: window.location.origin });
  }

  setRole(role: AppRole): void {
    if (this.secured) {
      return;
    }
    this.role.set(role);
    localStorage.setItem(this.storageKey, role);
  }

  private readStoredRole(): AppRole {
    const value = localStorage.getItem(this.storageKey);
    return value === 'CONSEILLER' ? 'CONSEILLER' : 'CLIENT';
  }
}
