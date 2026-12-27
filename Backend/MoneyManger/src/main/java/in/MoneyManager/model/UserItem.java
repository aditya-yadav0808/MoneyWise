package in.MoneyManager.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import java.math.BigDecimal;
import java.util.*;

@Getter @Setter @DynamoDbBean
public class UserItem extends Item {
    private String name, email, passwordHash, role, status, createdAt, lastLogin;
    private Prefs prefs;
    private List<String> readIds, clearedIds;
}
