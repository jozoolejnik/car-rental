package swissre.carrrental.rewards.service;

import swissre.carrrental.rewards.model.AppliedReward;
import swissre.carrrental.rewards.model.Reward;
import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class RewardsServiceImpl implements RewardsService {

    private final List<Reward> rewards;

    public RewardsServiceImpl(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public List<AppliedReward> calculateRewards(BigDecimal amountUsed, BigDecimal distanceKm, VehicleType vehicleType) {
        return rewards.stream()
                .filter(reward -> isEligible(amountUsed, distanceKm, vehicleType, reward))
                .map(reward -> new AppliedReward(reward, reward.amount()))
                .toList();
    }

    private boolean isEligible(BigDecimal amountUsed, BigDecimal distanceKm, VehicleType vehicleType, Reward reward) {
        if (vehicleType.key() != reward.eligibleVehicleType().key())
            return false;


        BigDecimal kwhPer100Km = amountUsed.divide(distanceKm, 10, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return reward.conditions().stream().allMatch(condition ->
                switch (condition.key()) {
                    case MIN_DISTANCE_KM -> distanceKm.compareTo(condition.threshold()) > 0;
                    case MAX_KWH_PER_100KM -> kwhPer100Km.compareTo(condition.threshold()) < 0;
                }
        );
    }
}
