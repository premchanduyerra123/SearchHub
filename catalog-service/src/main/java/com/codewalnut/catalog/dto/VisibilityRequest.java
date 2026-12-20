package com.codewalnut.catalog.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotNull;

public record VisibilityRequest(
  @NotNull
  @JsonDeserialize(using = StrictBooleanDeserializer.class)
  Boolean active
) {}
