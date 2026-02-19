package com.josedavid.franchise_api.controller;

import com.josedavid.franchise_api.dto.CreateBranchRequest;
import com.josedavid.franchise_api.dto.CreateFranchiseRequest;
import com.josedavid.franchise_api.dto.CreateProductRequest;
import com.josedavid.franchise_api.dto.TopStockResponse;
import com.josedavid.franchise_api.model.Branch;
import com.josedavid.franchise_api.model.Franchise;
import com.josedavid.franchise_api.model.Product;
import com.josedavid.franchise_api.service.FranchiseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/franchises")
@RequiredArgsConstructor
@Tag(name = "Franchise Management", description = "Reactive endpoints for franchises, branches and products")
public class FranchiseController {

    private final FranchiseService franchiseService;

    // =============================
    // CREATE
    // =============================

    @Operation(summary = "Create a new franchise")
    @PostMapping
    public Mono<Franchise> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.createFranchise(request.getName());
    }

    @Operation(summary = "Add a branch to a franchise")
    @PostMapping("/{franchiseId}/branches")
    public Mono<Branch> createBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {

        return franchiseService.createBranch(franchiseId, request.getName());
    }

    @Operation(summary = "Add a product to a branch")
    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    public Mono<Product> createProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody CreateProductRequest request) {

        return franchiseService.createProduct(
                franchiseId,
                branchId,
                request.getName(),
                request.getStock()
        );
    }

    // =============================
    // GET (NEW)
    // =============================

    @Operation(summary = "Get all franchises")
    @GetMapping
    public Flux<Franchise> getAllFranchises() {
        return franchiseService.getAllFranchises();
    }

    @Operation(summary = "Get branches by franchise")
    @GetMapping("/{franchiseId}/branches")
    public Flux<Branch> getBranches(@PathVariable String franchiseId) {
        return franchiseService.getBranchesByFranchise(franchiseId);
    }

    @Operation(summary = "Get products by branch")
    @GetMapping("/branches/{branchId}/products")
    public Flux<Product> getProductsByBranch(@PathVariable String branchId) {
        return franchiseService.getProductsByBranch(branchId);
    }

    @Operation(summary = "Get product with highest stock per branch")
    @GetMapping("/{franchiseId}/top-stock")
    public Flux<TopStockResponse> getTopStock(@PathVariable String franchiseId) {
        return franchiseService.getTopStockByFranchise(franchiseId);
    }

    // =============================
    // UPDATE / DELETE
    // =============================

    @Operation(summary = "Delete a product")
    @DeleteMapping("/{franchiseId}/products/{productId}")
    public Mono<Void> deleteProduct(
            @PathVariable String franchiseId,
            @PathVariable String productId) {

        return franchiseService.deleteProduct(franchiseId, productId);
    }

    @Operation(summary = "Update product stock")
    @PatchMapping("/{franchiseId}/products/{productId}/stock")
    public Mono<Void> updateStock(
            @PathVariable String franchiseId,
            @PathVariable String productId,
            @RequestParam Integer stock) {

        return franchiseService.updateStock(franchiseId, productId, stock);
    }

    @Operation(summary = "Update franchise name")
    @PatchMapping("/{franchiseId}/name")
    public Mono<Void> updateFranchiseName(
            @PathVariable String franchiseId,
            @RequestParam String name) {

        return franchiseService.updateFranchiseName(franchiseId, name);
    }

    @Operation(summary = "Update branch name")
    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<Void> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @RequestParam String name) {

        return franchiseService.updateBranchName(franchiseId, branchId, name);
    }

    @Operation(summary = "Update product name")
    @PatchMapping("/{franchiseId}/products/{productId}/name")
    public Mono<Void> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String productId,
            @RequestParam String name) {

        return franchiseService.updateProductName(franchiseId, productId, name);
    }

    // =============================
    // HEALTH
    // =============================

    @Operation(summary = "Health check endpoint")
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("OK");
    }
}
