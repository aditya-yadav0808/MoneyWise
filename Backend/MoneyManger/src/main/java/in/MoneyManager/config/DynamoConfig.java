package in.MoneyManager.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import java.net.URI;

@Configuration
public class DynamoConfig {
    @Bean
    DynamoDbClient dynamoDbClient(@Value("${app.dynamodb.region}") String region,
                                  @Value("${app.dynamodb.endpoint}") String endpoint) {
        var b = DynamoDbClient.builder().region(Region.of(region));
        if (!endpoint.isBlank()) {   // DynamoDB Local accepts any credentials
            b.endpointOverride(URI.create(endpoint))
             .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")));
        }
        return b.build();
    }

    @Bean
    DynamoDbEnhancedClient enhancedClient(DynamoDbClient client) {
        return DynamoDbEnhancedClient.builder().dynamoDbClient(client).build();
    }
}
