import axiosInstance from './AxiosIntances'
import { API_ROUTES } from '../assets/constants/ApiConstants'

import type {
  AddParticipantRequest,
  CreateDrawRequest,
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
