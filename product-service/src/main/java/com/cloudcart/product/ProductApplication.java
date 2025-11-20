package com.cloudcart.product;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SpringBootApplication
@RestController
@RequestMapping("/api/products")
public class ProductApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
    }

    @Value("${DYNAMODB_ENDPOINT:}")
    private String dynamoDbEndpoint;

    @Value("${AWS_REGION:us-east-1}")
    private String awsRegion;

    private final String TABLE_NAME = "Products";

    @Bean
    public DynamoDbClient dynamoDbClient() {
        var builder = DynamoDbClient.builder()
                .region(Region.of(awsRegion));
        
        if (!dynamoDbEndpoint.isEmpty()) {
            builder.endpointOverride(URI.create(dynamoDbEndpoint))
                   .credentialsProvider(StaticCredentialsProvider.create(
                           AwsBasicCredentials.create("test", "test")));
        }
        return builder.build();
    }

    // Create table on startup for demo
    @Bean
    public void initTable(DynamoDbClient client) {
        try {
            client.createTable(CreateTableRequest.builder()
                    .tableName(TABLE_NAME)
                    .keySchema(KeySchemaElement.builder().attributeName("id").keyType(KeyType.HASH).build())
                    .attributeDefinitions(AttributeDefinition.builder().attributeName("id").attributeType(ScalarAttributeType.S).build())
                    .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
                    .build());
        } catch (ResourceInUseException e) {
            System.out.println("Table already exists.");
        }
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product, DynamoDbClient client) {
        String id = UUID.randomUUID().toString();
        product.setId(id);
        
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("id", AttributeValue.builder().s(id).build());
        item.put("name", AttributeValue.builder().s(product.getName()).build());
        item.put("price", AttributeValue.builder().n(String.valueOf(product.getPrice())).build());
        item.put("stock", AttributeValue.builder().n(String.valueOf(product.getStock())).build());

        client.putItem(PutItemRequest.builder().tableName(TABLE_NAME).item(item).build());
        return product;
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable String id, DynamoDbClient client) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("id", AttributeValue.builder().s(id).build());
        
        GetItemResponse response = client.getItem(GetItemRequest.builder().tableName(TABLE_NAME).key(key).build());
        if (!response.hasItem()) throw new RuntimeException("Product not found");
        
        Map<String, AttributeValue> item = response.item();
        return new Product(
                item.get("id").s(),
                item.get("name").s(),
                Double.parseDouble(item.get("price").n()),
                Integer.parseInt(item.get("stock").n())
        );
    }
}

// Simple POJO
class Product {
    private String id;
    private String name;
    private double price;
    private int stock;
    
    // Constructors, Getters, Setters needed for Jackson
    public Product() {}
    public Product(String id, String name, double price, int stock) {
        this.id = id; this.name = name; this.price = price; this.stock = stock;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
}
