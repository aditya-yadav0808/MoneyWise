package in.MoneyManager.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import java.math.BigDecimal;
import java.util.*;

@Getter @Setter @DynamoDbBean
public class RecurringItem extends Item {
    private String type, categoryId, frequency, startDate, endDate, status, paymentMethod, description;
    private BigDecimal amount;
}
