import { api } from './client';
import type { IntakeResponse } from '../types/api';
export async function interpretWorkload(description: string): Promise<IntakeResponse> { const { data } = await api.post<IntakeResponse>('/v1/workload-intake/interpret', { description }); return data; }
