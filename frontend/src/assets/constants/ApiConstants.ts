export const API_ROUTES = {
  AUTH: {
    LOGIN: "/api/auth/login",
    REGISTER: "/api/auth/register",
    ME: "/api/auth/me"
  },
  DRAWS: {
    BASE: "/api/draws",
    DETAILS: (drawId: number) => `/api/draws/${drawId}`,
    PARTICIPANTS: (drawId: number) => `/api/draws/${drawId}/participants`,
    PARTICIPANT: (drawId: number, participantId: number) => `/api/draws/${drawId}/participants/${participantId}`,
    GENERATE: (drawId: number) => `/api/draws/${drawId}/generate`,
    FINISH: (drawId: number) => `/api/draws/${drawId}/finish`
  }
};
