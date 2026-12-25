export const currency = (value: number, digits = 2): string => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: digits, maximumFractionDigits: digits }).format(value);
export const compactCurrency = (value: number): string => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', notation: Math.abs(value) >= 10000 ? 'compact' : 'standard', maximumFractionDigits: 1 }).format(value);
export const number = (value: number): string => new Intl.NumberFormat('en-US').format(value);
export const titleCase = (value: string): string => value.split('_').map(w => w.charAt(0) + w.slice(1).toLowerCase()).join(' ');
