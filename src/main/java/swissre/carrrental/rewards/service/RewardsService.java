package swissre.carrrental.rewards.service;

import swissre.carrrental.rewards.model.AppliedReward;
import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;
import java.util.List;

public interface RewardsService {

    List<AppliedReward> calculateRewards(BigDecimal amountUsed, BigDecimal distanceKm, VehicleType vehicleType);

}
