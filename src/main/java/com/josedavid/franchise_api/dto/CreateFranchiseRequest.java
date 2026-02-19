package com.josedavid.franchise_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request payload for creating a new franchise")
public class CreateFranchiseRequest {

    @Schema(
            description = "Name of the franchise",
            example = "Nike",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Franchise name is required")
    private String name;

}
