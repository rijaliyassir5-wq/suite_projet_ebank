import type { Environment } from './environment.model';

/** Secured mode: real login with Keycloak, for a gateway started with the "secured" profile. */
export const environment: Environment = {
  keycloak: {
    url: 'http://localhost:8080',
    realm: 'ebank',
    clientId: 'angular-front',
  },
};
