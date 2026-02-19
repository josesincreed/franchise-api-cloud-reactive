package com.josedavid.franchise_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Response containing the product with the highest stock for a specific branch")
public class TopStockResponse {

    @Schema(
            description = "Identifier of the branch",
            example = "79c37c99-ec0b-4f5d-8d4d-002e1b1a3c5b"
    )
    private String branchId;

    @Schema(
            description = "Identifier of the product",
            example = "b6c8d9a7-b918-4500-910f-5ae96f90527e"
    )
    private String productId;

    @Schema(
            description = "Name of the product with highest stock",
            example = "Camisa Premium"
    )
    private String productName;

    @Schema(
            description = "Stock quantity available",
            example = "90"
    )
    private Integer stock;

}
