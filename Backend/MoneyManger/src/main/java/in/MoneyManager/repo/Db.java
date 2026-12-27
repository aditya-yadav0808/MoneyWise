package in.MoneyManager.repo;

import in.MoneyManager.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.*;
import java.util.*;

/**
 * Single-table access.
 *   USER#<id>     PROFILE | TX#<id> | BUD#<id> | CAT#<id> | GOAL#<id> | REC#<id>
 *   EMAIL#<email> LOCK            (keeps emails unique)
 *   GLOBAL        CAT#<id> | CONFIG | AUDIT#<timestamp>#<id>
 */
@Repository
public class Db {
    private static final Expression NEW = Expression.builder().expression("attribute_not_exists(pk)").build();

    private final DynamoDbEnhancedClient client;
    private final String name;

    public Db(DynamoDbEnhancedClient client, @Value("${app.dynamodb.table}") String name) {
        this.client = client;
        this.name = name;
    }

    private <T> DynamoDbTable<T> table(Class<T> type) {
        return client.table(name, TableSchema.fromBean(type));
    }

    private static Key key(String pk, String sk) {
        return Key.builder().partitionValue(pk).sortValue(sk).build();
    }

    public void createTableIfMissing() {
        try {
            table(Item.class).createTable();
        } catch (ResourceInUseException alreadyThere) {
            // nothing to do
        }
    }

    public <T extends Item> Optional<T> get(Class<T> type, String pk, String sk) {
        return Optional.ofNullable(table(type).getItem(key(pk, sk)));
    }

    /** All items of one partition whose sort key starts with the prefix. */
    public <T extends Item> List<T> list(Class<T> type, String pk, String prefix) {
        var condition = QueryConditional.sortBeginsWith(key(pk, prefix));
        return table(type).query(condition).items().stream().toList();
    }

    /** Across all users (admin screens only). A scan is fine at demo scale; add a GSI for large data. */
    public <T extends Item> List<T> scan(Class<T> type, String prefix) {
        var filter = Expression.builder().expression("begins_with(sk, :p)")
                .putExpressionValue(":p", AttributeValue.fromS(prefix)).build();
        return table(type).scan(ScanEnhancedRequest.builder().filterExpression(filter).build())
                .items().stream().toList();
    }

    public <T extends Item> void put(Class<T> type, T item) {
        table(type).putItem(item);
    }

    /** Returns false if an item with the same key already exists. */
    public <T extends Item> boolean create(Class<T> type, T item) {
        try {
            table(type).putItem(PutItemEnhancedRequest.builder(type).item(item).conditionExpression(NEW).build());
            return true;
        } catch (ConditionalCheckFailedException exists) {
            return false;
        }
    }

    public void delete(String pk, String sk) {
        table(Item.class).deleteItem(key(pk, sk));
    }

    /**
     * Saves a user and claims the email in one transaction. oldEmail is null for a new account.
     * Returns false if the email is taken.
     */
    public boolean saveUserWithEmail(UserItem user, String oldEmail) {
        var lock = new EmailLock();
        lock.setPk("EMAIL#" + user.getEmail().toLowerCase());
        lock.setSk("LOCK");
        lock.setUserId(user.getId());
        try {
            client.transactWriteItems(tx -> {
                tx.addPutItem(table(EmailLock.class), TransactPutItemEnhancedRequest.builder(EmailLock.class)
                        .item(lock).conditionExpression(NEW).build());
                tx.addPutItem(table(UserItem.class), user);
                if (oldEmail != null) tx.addDeleteItem(table(Item.class), key("EMAIL#" + oldEmail.toLowerCase(), "LOCK"));
            });
            return true;
        } catch (TransactionCanceledException taken) {
            return false;
        }
    }
}
