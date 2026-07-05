import { Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface CalcResult {
  investedAmount: number;
  estReturns: number;
  estCorpus: number;
  /** Corpus expressed in today's money after discounting inflation. */
  inflationAdjustedCorpus: number;
}

/**
 * Client-side retirement projection. Combines the future value of a one-time
 * lump sum with the future value of a monthly SIP (contributions at the start of
 * each month), both compounded monthly at the expected annual return.
 */
@Component({
  selector: 'app-retirement-calculator',
  imports: [FormsModule],
  templateUrl: './retirement-calculator.html',
  styleUrl: './retirement-calculator.scss',
})
export class RetirementCalculator {
  // Inputs (defaults mirror the reference mockup).
  readonly currentAge = signal(22);
  readonly retirementAge = signal(60);
  readonly currentSavings = signal(250000);
  readonly monthlySip = signal(10000);
  readonly expectedReturn = signal(10);
  readonly inflationRate = signal(6);

  /** Horizon is derived from the two ages. */
  readonly horizonYears = computed(() =>
    Math.max(0, this.retirementAge() - this.currentAge())
  );

  readonly result = computed<CalcResult>(() => {
    const years = this.horizonYears();
    const n = years * 12;
    const r = this.expectedReturn() / 100 / 12;
    const lump = this.currentSavings();
    const sip = this.monthlySip();

    // Future value of the lump sum.
    const fvLump = r === 0 ? lump : lump * Math.pow(1 + r, n);

    // Future value of the SIP (annuity due — invested at start of each month).
    const fvSip =
      r === 0 ? sip * n : sip * ((Math.pow(1 + r, n) - 1) / r) * (1 + r);

    const estCorpus = fvLump + fvSip;
    const investedAmount = lump + sip * n;
    const estReturns = Math.max(0, estCorpus - investedAmount);

    const inflationAdjustedCorpus =
      estCorpus / Math.pow(1 + this.inflationRate() / 100, years);

    return { investedAmount, estReturns, estCorpus, inflationAdjustedCorpus };
  });

  /** Formats a number as Indian-style currency, e.g. ₹48,50,000. */
  formatInr(value: number): string {
    return (
      '₹ ' +
      new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(
        Math.round(value)
      )
    );
  }

  reset(): void {
    this.currentAge.set(22);
    this.retirementAge.set(60);
    this.currentSavings.set(250000);
    this.monthlySip.set(10000);
    this.expectedReturn.set(10);
    this.inflationRate.set(6);
  }
}
