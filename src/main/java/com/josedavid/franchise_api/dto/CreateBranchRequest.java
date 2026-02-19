package com.josedavid.franchise_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request payload for creating a new branch inside a franchise")
public class CreateBranchRequest {

    @Schema(
            description = "Name of the branch",
            example = "Sucursal Centro",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Branch name is required")
    private String name;

}
