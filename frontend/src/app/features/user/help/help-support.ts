import { Component } from '@angular/core';

@Component({
  selector: 'app-help-support',
  imports: [],
  templateUrl: './help-support.html',
  styleUrl: './help-support.scss',
})
export class HelpSupport {
  openFaq: number | null = null;

  readonly faqs = [
    { q: 'What is the guaranteed return rate on my investment?', a: 'You choose a rate between 7.0% and 8.0% per annum when creating a goal. This rate is locked for the lifetime of your goal and compounds monthly regardless of market conditions. The trust bears the risk.' },
    { q: 'Can I invest a large lump sum at once?', a: 'Yes. Any single deposit of ₹5,00,000 or more is flagged as a "big deposit" and requires trustee approval before it enters the pool. Smaller deposits are approved automatically.' },
    { q: 'What is the minimum lock-in period?', a: 'All goals have a 12-month minimum lock-in. Withdrawal requests raised during this period are blocked. After 12 months you may withdraw, but a 2% penalty applies if the goal has not yet matured.' },
    { q: 'What is a premature withdrawal penalty?', a: 'If you withdraw after the 12-month lock-in but before your goal\'s maturity date, a 2% penalty is deducted from the requested amount. No penalty applies at or after maturity.' },
    { q: 'How long does a withdrawal request take?', a: 'Once you raise a withdrawal claim, the trustee reviews and approves or rejects it. This usually takes 2–5 business days. You will be notified of the decision.' },
    { q: 'What is SIP?', a: 'SIP (Systematic Investment Plan) is a recurring monthly contribution toward your goal. You set the monthly amount when creating the goal, and the platform reminds you each month.' },
    { q: 'Can I have multiple investment goals?', a: 'Yes, you can create as many goals as you like — each with its own target, tenure, and promised rate.' },
    { q: 'How do I complete KYC verification?', a: 'Go to Bank Details & KYC in the sidebar. Complete the 4-step wizard: Link Bank Account → Identity Verification → Nominee Details → FATCA info. Our team verifies within 2–3 business days.' },
  ];

  toggle(i: number): void {
    this.openFaq = this.openFaq === i ? null : i;
  }
}
