package in.MoneyManager.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import java.math.BigDecimal;
import java.util.*;

@Getter @Setter @DynamoDbBean
public class TxItem extends Item {
    private String type, categoryId, date, paymentMethod, description, notes, recurringId, dueDate, createdAt;
    private BigDecimal amount;
}
