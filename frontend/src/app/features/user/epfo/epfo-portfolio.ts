import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** 
 * EPFO Portfolio page — placeholder for Phase 2.
 * EPFO (Employees' Provident Fund Organisation) integration requires
 * UAN-based auth which is out of scope for the current phase.
 */
@Component({
  selector: 'app-epfo-portfolio',
  imports: [RouterLink],
  templateUrl: './epfo-portfolio.html',
  styleUrl: './epfo-portfolio.scss',
})
export class EpfoPortfolio {}
