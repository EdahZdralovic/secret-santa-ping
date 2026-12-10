package com.secretsanta.dto.response;

import java.util.List;

public record MyGroupsResponse(
   List <DrawResponse> createdGroups,
   List<DrawResponse> invitedGroups
) {}
