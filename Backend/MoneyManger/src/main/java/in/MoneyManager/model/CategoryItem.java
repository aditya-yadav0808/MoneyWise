package in.MoneyManager.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import java.math.BigDecimal;
import java.util.*;

@Getter @Setter @DynamoDbBean
public class CategoryItem extends Item {
    private String name, type, icon, color;
    private Boolean global, active;
}
