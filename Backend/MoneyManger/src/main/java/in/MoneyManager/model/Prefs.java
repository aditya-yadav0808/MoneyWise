package in.MoneyManager.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Getter @Setter @DynamoDbBean
public class Prefs {
    private String currency = "INR";
    private String dateFormat = "DD MMM YYYY";
    private Boolean notifyBudget = true, notifyRecurring = true, notifyGoals = true;
}
