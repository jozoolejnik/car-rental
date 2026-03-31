package swissre.carrrental.rewards.model;

import java.math.BigDecimal;

public record AppliedReward(Reward reward, BigDecimal discount) {
}
