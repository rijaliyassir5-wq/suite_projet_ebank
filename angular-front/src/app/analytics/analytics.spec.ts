import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Analytics } from './analytics';

describe('Analytics', () => {
  it('shows the dashboard totals', async () => {
    TestBed.configureTestingModule({
      imports: [Analytics],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(Analytics);
    fixture.detectChanges();
    TestBed.inject(HttpTestingController).expectOne({ method: 'GET' }).flush({
      totalEvents: 3,
      totalBalanceObserved: 300,
      creditCount: 2,
      totalCreditAmount: 15000,
      eventsByType: {},
      recentEvents: [],
    });
    await fixture.whenStable();

    const values = [...fixture.nativeElement.querySelectorAll('.value')].map((e: Element) => e.textContent);
    expect(values).toEqual(['3', '300', '2', '15,000']);
  });
});
