package in.MoneyManager.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import java.math.BigDecimal;
import java.util.*;

@Getter @Setter @DynamoDbBean
public class ConfigItem extends Item {
    private String appName, defaultCurrency;
    private Boolean allowRegistration, maintenanceBanner;
    private Integer sessionTimeoutMin;
}
