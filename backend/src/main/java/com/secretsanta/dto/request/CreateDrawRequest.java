package com.secretsanta.dto.request;

import java.time.LocalDate;

public record CreateDrawRequest(
   String title,
   String description,
   Float budget,
   LocalDate exchangeDate,
   String placeOfExchange
) {}
