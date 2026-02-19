package com.josedavid.franchise_api.service;

import com.josedavid.franchise_api.dto.TopStockResponse;
import com.josedavid.franchise_api.model.Branch;
import com.josedavid.franchise_api.model.Franchise;
import com.josedavid.franchise_api.model.Product;
import com.josedavid.franchise_api.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FranchiseService {

    private final FranchiseRepository franchiseRepository;

    // =============================
    // CREATE OPERATIONS
    // =============================

    public Mono<Franchise> createFranchise(String name) {
        Franchise franchise = Franchise.builder().name(name).build();
        return franchiseRepository.save(franchise);
    }

    public Mono<Branch> createBranch(String franchiseId, String name) {
        Branch branch = Branch.builder()
                .franchiseId(franchiseId)
                .name(name)
                .build();
        return franchiseRepository.saveBranch(branch);
    }

    public Mono<Product> createProduct(String franchiseId, String branchId, String name, Integer stock) {
        Product product = Product.builder()
                .franchiseId(franchiseId)
                .branchId(branchId)
                .name(name)
                .stock(stock)
                .build();
        return franchiseRepository.saveProduct(product);
    }

    // =============================
    // GET OPERATIONS (USING GSI)
    // =============================

    public Flux<Franchise> getAllFranchises() {
        return franchiseRepository.findAllFranchises()
                .flatMapMany(Flux::fromIterable)
                .map(item -> Franchise.builder()
                        .id(item.get("PK").s().replace("FRANCHISE#", ""))
                        .name(item.get("name").s())
                        .build()
                );
    }

    public Flux<Branch> getBranchesByFranchise(String franchiseId) {
        return franchiseRepository.findBranchesByFranchise(franchiseId)
                .flatMapMany(Flux::fromIterable)
                .filter(item -> item.get("SK").s().startsWith("BRANCH#"))
                .map(item -> Branch.builder()
                        .id(item.get("SK").s().replace("BRANCH#", ""))
                        .franchiseId(franchiseId)
                        .name(item.get("name").s())
                        .build()
                );
    }

    public Flux<Product> getProductsByBranch(String branchId) {
        return franchiseRepository.findProductsByBranch(branchId)
                .flatMapMany(Flux::fromIterable)
                .map(item -> Product.builder()
                        .id(item.get("SK").s().replace("PRODUCT#", ""))
                        .franchiseId(item.get("PK").s().replace("FRANCHISE#", ""))
                        .branchId(branchId)
                        .name(item.get("name").s())
                        .stock(Integer.parseInt(item.get("stock").n()))
                        .build()
                );

    }

    // =============================
    // ANALYTICS
    // =============================

    public Flux<TopStockResponse> getTopStockByFranchise(String franchiseId) {

        return franchiseRepository.findAllByFranchise(franchiseId)
                .flatMapMany(Flux::fromIterable)
                .filter(item -> item.get("SK").s().startsWith("PRODUCT#"))
                .map(item -> Map.of(
                        "branchId", item.get("branchId").s(),
                        "productId", item.get("SK").s().replace("PRODUCT#", ""),
                        "name", item.get("name").s(),
                        "stock", Integer.parseInt(item.get("stock").n())
                ))
                .collect(Collectors.groupingBy(m -> m.get("branchId")))
                .flatMapMany(grouped -> Flux.fromIterable(
                        grouped.values().stream()
                                .map(list -> list.stream()
                                        .max(Comparator.comparing(m -> (Integer) m.get("stock")))
                                        .orElseThrow())
                                .map(m -> new TopStockResponse(
                                        (String) m.get("branchId"),
                                        (String) m.get("productId"),
                                        (String) m.get("name"),
                                        (Integer) m.get("stock")
                                ))
                                .toList()
                ));
    }

    // =============================
    // UPDATE / DELETE
    // =============================

    public Mono<Void> deleteProduct(String franchiseId, String productId) {
        return franchiseRepository.deleteProduct(franchiseId, productId);
    }

    public Mono<Void> updateStock(String franchiseId, String productId, Integer stock) {
        return franchiseRepository.updateStock(franchiseId, productId, stock);
    }

    public Mono<Void> updateFranchiseName(String franchiseId, String newName) {
        return franchiseRepository.updateFranchiseName(franchiseId, newName);
    }

    public Mono<Void> updateBranchName(String franchiseId, String branchId, String newName) {
        return franchiseRepository.updateBranchName(franchiseId, branchId, newName);
    }

    public Mono<Void> updateProductName(String franchiseId, String productId, String newName) {
        return franchiseRepository.updateProductName(franchiseId, productId, newName);
    }
}
