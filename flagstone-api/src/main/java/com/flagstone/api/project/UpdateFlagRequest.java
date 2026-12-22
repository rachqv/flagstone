package com.flagstone.api.project;

import jakarta.validation.constraints.NotNull;

record UpdateFlagRequest(@NotNull Boolean enabled) {
}
