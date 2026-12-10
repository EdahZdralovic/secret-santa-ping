import type { DrawStatus } from '../../types/DrawTypes.ts'

export const OWNER_STATUS_LABELS: Record<DrawStatus, string> = {
  DRAFT: "Not drawn yet",
  GENERATED: "Ready to finish",
  FINISHED: "Names drawn"
};

export const MEMBER_STATUS_LABELS: Record<DrawStatus, string> = {
  DRAFT: "Awaiting draw",
  GENERATED: "Awaiting draw",
  FINISHED: "Names drawn"
};
