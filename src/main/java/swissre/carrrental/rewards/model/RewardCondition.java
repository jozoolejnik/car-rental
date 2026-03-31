package swissre.carrrental.rewards.model;

import java.math.BigDecimal;

public record RewardCondition(RewardConditionKey key, BigDecimal threshold) {
}
