import { describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import { ContributionBreakdown } from './ContributionBreakdown';
import { SavingsGuidance } from './ResultsPage';
import type { EstimateResponse, Optimization } from '../../types/api';

const optimization: Optimization = {
  baselineMonthlyCost: 120,
  routedMonthlyCost: 125,
  routingSavings: -5,
  cachingSavings: 8,
  batchSavings: 0,
  committedCapacitySavings: 0,
  optimizedMonthlyCost: 117,
  totalSavings: 3,
  savingsPercentage: 2.5,
  routingApplied: true,
  cachingApplied: true,
  batchApplied: false,
  committedCapacityApplied: false,
  routingBreakdown: [],
};

const estimate = (monthlySavings: number): EstimateResponse => ({
  workloadCount: 1,
  totalCurrentMonthlyCost: 120,
  totalOptimizedMonthlyCost: 120 - monthlySavings,
  totalMonthlySavings: monthlySavings,
  totalSavingsPercentage: monthlySavings / 1.2,
  totalAnnualCost: 1440,
  totalAnnualSavings: monthlySavings * 12,
  workloads: [],
});

describe('results savings presentation', () => {
  it('keeps negative optimization contributions visible and labels their cost impact', () => {
    render(<ContributionBreakdown optimization={optimization} />);
    expect(screen.getByText('Routing')).toBeTruthy();
    expect(screen.getByText('Increased estimated cost')).toBeTruthy();
    expect(screen.getByLabelText(/negative values increase estimated cost/i)).toBeTruthy();
  });

  it('explains a negative total and lets the user revisit assumptions', () => {
    const onEdit = vi.fn();
    render(<SavingsGuidance result={estimate(-12)} onEdit={onEdit} />);
    expect(screen.getByText('This scenario increases estimated spend.')).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Review assumptions' }));
    expect(onEdit).toHaveBeenCalledOnce();
  });

  it('shows the committed-capacity context for large modeled savings', () => {
    render(<SavingsGuidance result={estimate(1500)} onEdit={vi.fn()} />);
    expect(screen.getByText('Modeled savings exceed $1,000.00 per month.')).toBeTruthy();
  });

  it('sets honest context for modest savings', () => {
    render(<SavingsGuidance result={estimate(20)} onEdit={vi.fn()} />);
    expect(screen.getByText('Estimated savings are relatively small.')).toBeTruthy();
  });
});
