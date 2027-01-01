import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Credits } from './credits';

describe('Credits', () => {
  it('shows why a request was refused', async () => {
    TestBed.configureTestingModule({
      imports: [Credits],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(Credits);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    http.expectOne({ method: 'GET' }).flush([]);

    fixture.componentInstance.requestCredit();
    http
      .expectOne({ method: 'POST' })
      .flush({ detail: 'Montant invalide' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Montant invalide');
  });
});
