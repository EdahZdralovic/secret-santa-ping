package com.secretsanta.dto.response;

import java.util.List;

public record DrawDetailsResponse(
   DrawResponse draw,
   List<ParticipantResponse> participants,
   List<PairResponse> pairs,
   ParticipantResponse myRecipient,
   Long currentParticipantId,
   Long organizerParticipantId
) {}