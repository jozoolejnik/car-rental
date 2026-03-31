package swissre.carrrental.rewards.model;

import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;
import java.util.List;

public record Reward(RewardKey key, BigDecimal amount, VehicleType eligibleVehicleType, List<RewardCondition> conditions) {
}
