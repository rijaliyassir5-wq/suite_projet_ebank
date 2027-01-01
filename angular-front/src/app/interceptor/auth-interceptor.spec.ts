import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Auth } from '../services/auth';
import { authInterceptor } from './auth-interceptor';

describe('authInterceptor', () => {
  async function authorizationSentTo(url: string, secured: boolean): Promise<string | null> {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: Auth, useValue: { secured, token: () => Promise.resolve('abc') } },
      ],
    });
    TestBed.inject(HttpClient).get(url).subscribe();
    await new Promise((resolve) => setTimeout(resolve));
    return TestBed.inject(HttpTestingController).expectOne(url).request.headers.get('Authorization');
  }

  it('sends the token to the gateway', async () => {
    expect(await authorizationSentTo('http://localhost:9999/x', true)).toBe('Bearer abc');
  });

  it('never sends the token to another site', async () => {
    expect(await authorizationSentTo('http://localhost:9999.evil.test/x', true)).toBeNull();
  });

  it('sends nothing in demo mode', async () => {
    expect(await authorizationSentTo('http://localhost:9999/x', false)).toBeNull();
  });
});
