import type { MyGroupsResponse } from '../../types/DrawTypes'

export const mockUser = {
  firstName: 'AleS',
  lastName: 'Rivera',
}

export const mockGroups: MyGroupsResponse = {
  createdGroups: [
    {
      id: 1,
      title: 'Home for the Holidays',
      description: 'Family Christmas exchange',
      organizerName: 'Alex Rivera',
      participantCount: 6,
      exchangeDate: '2026-12-24',
      placeOfExchange: null,
      budget: 40,
      status: 'FINISHED',
      isOrganizer: true,
      isParticipant: true,
    },
  ],
  invitedGroups: [
    {
      id: 2,
      title: 'Studio Gift Swap',
      description: 'Christmas at work',
      organizerName: 'Priya Shah',
      participantCount: 8,
      exchangeDate: '2026-12-18',
      placeOfExchange: null,
      budget: 25,
      status: 'FINISHED',
      isOrganizer: false,
      isParticipant: true,
    },
  ],
}
