export interface KeycloakSettings {
  url: string;
  realm: string;
  clientId: string;
}

export interface Environment {
  /** Null in demo mode. */
  keycloak: KeycloakSettings | null;
}
