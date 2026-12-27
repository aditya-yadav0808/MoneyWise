package in.MoneyManager.model;

import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

/** Base of every item in the single table. */
@Setter @DynamoDbBean
public class Item {
    private String pk;
    private String sk;
    private String id;
    private String userId;

    @DynamoDbPartitionKey
    public String getPk() { return pk; }
    @DynamoDbSortKey
    public String getSk() { return sk; }
    public String getId() { return id; }
    public String getUserId() { return userId; }
}
