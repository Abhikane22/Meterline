import { api } from './client';
import type { EstimateResponse } from '../types/api';
export type PublicReport = { publicId: string; createdAt: string; report: EstimateResponse };
export type LeadDetails = { email: string; companyName?: string; role?: string; spendBand?: '' | 'UNDER_50' | '50_250' | '250_1000' | 'OVER_1000'; contactConsent: boolean };
export async function saveReport(report: EstimateResponse, lead?: LeadDetails) {
  const { data } = await api.post<{ publicId: string; emailStatus: string; message: string }>('/v1/reports', { report, ...(lead ?? {}) });
  return data;
}
export async function getPublicReport(id: string) {
  const { data } = await api.get<PublicReport>(`/v1/reports/${encodeURIComponent(id)}`);
  return data;
}
