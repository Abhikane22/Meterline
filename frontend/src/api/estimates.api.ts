import { api } from './client';
import type { EstimateRequest, EstimateResponse } from '../types/api';
export async function createEstimate(request: EstimateRequest): Promise<EstimateResponse> { const { data } = await api.post<EstimateResponse>('/v1/cost-estimates', request); return data; }
