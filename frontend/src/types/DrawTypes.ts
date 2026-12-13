export type DrawStatus = "DRAFT" | "GENERATED" | "FINISHED";

export interface DrawResponse {
  id: number;
  title: string;
  description: string | null;
  budget: number | null;
  exchangeDate: string | null;
  placeOfExchange: string | null;
  organizerName: string;
  participantCount: number;
  status: DrawStatus;
  isOrganizer: boolean;
  isParticipant: boolean;
}

export interface MyGroupsResponse {
  createdGroups: DrawResponse[];
  invitedGroups: DrawResponse[];
}

export interface CreateDrawRequest {
  title: string;
  description: string | null;
  budget: number | null;
  exchangeDate: string | null;
  placeOfExchange: string | null;
}

export interface SaveDraftRequest extends CreateDrawRequest {
  participants: AddParticipantRequest[];
}

export interface AddParticipantRequest {
  name: string;
  email: string;
}

export interface ParticipantResponse {
  id: number;
  name: string;
  email: string | null;
  linked: boolean | null;
}

export interface PairResponse {
  giverId: number;
  giverName: string;
  receiverId: number;
  receiverName: string;
}

export interface DrawDetailsResponse {
  draw: DrawResponse;
  participants: ParticipantResponse[];
  pairs: PairResponse[];
  myRecipient: ParticipantResponse | null;
  currentParticipantId: number | null;
  organizerParticipantId: number | null;
}

export interface ExchangeFormValues {
  description?: string;
  title: string;
  exchangeDate: string;
  budget: string;
  placeOfExchange: string;
}

export interface ParticipantFormRow {
  id: number;
  name: string;
  email: string;
}

export interface PairingRow {
  id: number
  giver: string
  recipient: string
}
