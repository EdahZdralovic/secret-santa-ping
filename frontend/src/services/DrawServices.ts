import axiosInstance from './AxiosIntances'
import { API_ROUTES } from '../assets/constants/ApiConstants'

import type {
  AddParticipantRequest,
  CreateDrawRequest,
  SaveDraftRequest,
  DrawDetailsResponse,
  DrawResponse,
  MyGroupsResponse,
  PairResponse,
  ParticipantResponse,
} from '../types/DrawTypes'

export async function getMyGroups(): Promise<MyGroupsResponse> {
  const response = await axiosInstance.get<MyGroupsResponse>(API_ROUTES.DRAWS.BASE)
  return response.data
}

export async function createDraw(request: CreateDrawRequest): Promise<DrawResponse> {
  const response = await axiosInstance.post<DrawResponse>(API_ROUTES.DRAWS.BASE, request)
  return response.data
}

export async function getDrawDetails(drawId: number): Promise<DrawDetailsResponse> {
  const response = await axiosInstance.get<DrawDetailsResponse>(API_ROUTES.DRAWS.DETAILS(drawId))
  return response.data
}

export async function addParticipant(
  drawId: number,
  request: AddParticipantRequest,
): Promise<ParticipantResponse> {
  const response = await axiosInstance.post<ParticipantResponse>(
    API_ROUTES.DRAWS.PARTICIPANTS(drawId),
    request,
  )
  return response.data
}

export async function removeParticipant(drawId: number, participantId: number): Promise<void> {
  await axiosInstance.delete(API_ROUTES.DRAWS.PARTICIPANT(drawId, participantId))
}

export async function generatePairs(drawId: number): Promise<PairResponse[]> {
  const response = await axiosInstance.post<PairResponse[]>(API_ROUTES.DRAWS.GENERATE(drawId))
  return response.data
}

export async function finishDraw(drawId: number): Promise<DrawResponse> {
  const response = await axiosInstance.post<DrawResponse>(API_ROUTES.DRAWS.FINISH(drawId))
  return response.data
}

export async function finishGuestDraw(
  previewId: string,
  draw: CreateDrawRequest,
  circle: AddParticipantRequest[],
) {
  await axiosInstance.post('/api/guest-draws/finish', { previewId, draw, circle })
}

export async function saveDraft(request: SaveDraftRequest): Promise<DrawDetailsResponse> {
  return (await axiosInstance.post<DrawDetailsResponse>(API_ROUTES.DRAWS.SAVE_DRAFT, request)).data
}

export async function updateDraft(
  id: number,
  request: SaveDraftRequest,
): Promise<DrawDetailsResponse> {
  return (await axiosInstance.put<DrawDetailsResponse>(API_ROUTES.DRAWS.UPDATE_DRAFT(id), request))
    .data
}
