package com.josedavid.franchise_api.repository;

import com.josedavid.franchise_api.model.Branch;
import com.josedavid.franchise_api.model.Franchise;
import com.josedavid.franchise_api.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder;

@Repository
@RequiredArgsConstructor
public class FranchiseRepository {

    private final DynamoDbAsyncClient dynamoDbAsyncClient;

    @Value("${aws.dynamodb.table-name}")
    private String tableName;

    // =============================
    // CREATE
    // =============================

    public Mono<Franchise> save(Franchise franchise) {

        String id = UUID.randomUUID().toString();
        franchise.setId(id);

        Map<String, AttributeValue> item = new HashMap<>();

        item.put("PK", builder().s("FRANCHISE#" + id).build());
        item.put("SK", builder().s("METADATA").build());
        item.put("name", builder().s(franchise.getName()).build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.putItem(request))
                .thenReturn(franchise);
    }

    public Mono<Branch> saveBranch(Branch branch) {

        String id = UUID.randomUUID().toString();
        branch.setId(id);

        Map<String, AttributeValue> item = new HashMap<>();

        item.put("PK", builder().s("FRANCHISE#" + branch.getFranchiseId()).build());
        item.put("SK", builder().s("BRANCH#" + id).build());
        item.put("name", builder().s(branch.getName()).build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.putItem(request))
                .thenReturn(branch);
    }

    public Mono<Product> saveProduct(Product product) {

        String id = UUID.randomUUID().toString();
        product.setId(id);

        Map<String, AttributeValue> item = new HashMap<>();

        item.put("PK", builder().s("FRANCHISE#" + product.getFranchiseId()).build());
        item.put("SK", builder().s("PRODUCT#" + id).build());
        item.put("branchId", builder().s(product.getBranchId()).build());
        item.put("name", builder().s(product.getName()).build());
        item.put("stock", builder().n(String.valueOf(product.getStock())).build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.putItem(request))
                .thenReturn(product);
    }

    // =============================
    // GSI QUERIES
    // =============================

    // GSI1 → SK = METADATA
    public Mono<List<Map<String, AttributeValue>>> findAllFranchises() {

        QueryRequest request = QueryRequest.builder()
                .tableName(tableName)
                .indexName("GSI1")
                .keyConditionExpression("SK = :sk")
                .expressionAttributeValues(Map.of(
                        ":sk", builder().s("METADATA").build()
                ))
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.query(request))
                .map(QueryResponse::items);
    }

    // GSI2 → PK = FRANCHISE#id , begins_with(SK, 'BRANCH#')
    public Mono<List<Map<String, AttributeValue>>> findBranchesByFranchise(String franchiseId) {

        QueryRequest request = QueryRequest.builder()
                .tableName(tableName)
                .indexName("GSI2")
                .keyConditionExpression("PK = :pk AND begins_with(SK, :prefix)")
                .expressionAttributeValues(Map.of(
                        ":pk", builder().s("FRANCHISE#" + franchiseId).build(),
                        ":prefix", builder().s("BRANCH#").build()
                ))
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.query(request))
                .map(QueryResponse::items);
    }

    // GSI3 → branchId = X
    public Mono<List<Map<String, AttributeValue>>> findProductsByBranch(String branchId) {

        QueryRequest request = QueryRequest.builder()
                .tableName(tableName)
                .indexName("GSI3")
                .keyConditionExpression("branchId = :branchId")
                .expressionAttributeValues(Map.of(
                        ":branchId", builder().s(branchId).build()
                ))
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.query(request))
                .map(QueryResponse::items);
    }

    // =============================
    // EXISTING METHODS
    // =============================

    public Mono<List<Map<String, AttributeValue>>> findAllByFranchise(String franchiseId) {

        QueryRequest request = QueryRequest.builder()
                .tableName(tableName)
                .keyConditionExpression("PK = :pk")
                .expressionAttributeValues(Map.of(
                        ":pk", builder().s("FRANCHISE#" + franchiseId).build()
                ))
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.query(request))
                .map(QueryResponse::items);
    }

    public Mono<Void> deleteProduct(String franchiseId, String productId) {

        Map<String, AttributeValue> key = new HashMap<>();
        key.put("PK", builder().s("FRANCHISE#" + franchiseId).build());
        key.put("SK", builder().s("PRODUCT#" + productId).build());

        DeleteItemRequest request = DeleteItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.deleteItem(request)).then();
    }

    public Mono<Void> updateStock(String franchiseId, String productId, Integer stock) {

        Map<String, AttributeValue> key = new HashMap<>();
        key.put("PK", builder().s("FRANCHISE#" + franchiseId).build());
        key.put("SK", builder().s("PRODUCT#" + productId).build());

        Map<String, AttributeValue> values = new HashMap<>();
        values.put(":stock", builder().n(String.valueOf(stock)).build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .updateExpression("SET stock = :stock")
                .expressionAttributeValues(values)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.updateItem(request)).then();
    }

    public Mono<Void> updateFranchiseName(String franchiseId, String newName) {

        Map<String, AttributeValue> key = new HashMap<>();
        key.put("PK", builder().s("FRANCHISE#" + franchiseId).build());
        key.put("SK", builder().s("METADATA").build());

        Map<String, AttributeValue> values = new HashMap<>();
        values.put(":name", builder().s(newName).build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .updateExpression("SET #n = :name")
                .expressionAttributeNames(Map.of("#n", "name"))
                .expressionAttributeValues(values)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.updateItem(request)).then();
    }

    public Mono<Void> updateBranchName(String franchiseId, String branchId, String newName) {

        Map<String, AttributeValue> key = new HashMap<>();
        key.put("PK", builder().s("FRANCHISE#" + franchiseId).build());
        key.put("SK", builder().s("BRANCH#" + branchId).build());

        Map<String, AttributeValue> values = new HashMap<>();
        values.put(":name", builder().s(newName).build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .updateExpression("SET #n = :name")
                .expressionAttributeNames(Map.of("#n", "name"))
                .expressionAttributeValues(values)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.updateItem(request)).then();
    }

    public Mono<Void> updateProductName(String franchiseId, String productId, String newName) {

        Map<String, AttributeValue> key = new HashMap<>();
        key.put("PK", builder().s("FRANCHISE#" + franchiseId).build());
        key.put("SK", builder().s("PRODUCT#" + productId).build());

        Map<String, AttributeValue> values = new HashMap<>();
        values.put(":name", builder().s(newName).build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .updateExpression("SET #n = :name")
                .expressionAttributeNames(Map.of("#n", "name"))
                .expressionAttributeValues(values)
                .build();

        return Mono.fromFuture(dynamoDbAsyncClient.updateItem(request)).then();
    }
}
