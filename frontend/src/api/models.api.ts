import { api } from './client';
import type { Model, Provider, QualityTier } from '../types/api';
export async function getModels(filters?: { provider?: Provider; qualityTier?: QualityTier }): Promise<Model[]> { const { data } = await api.get<Model[]>('/v1/models', { params: filters }); return data; }
