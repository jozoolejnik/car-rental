package swissre.carrrental.costs;

import swissre.carrrental.pricing.model.*;
import swissre.carrrental.rewards.model.AppliedReward;
import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;
import java.util.List;

public record CostsSummary(
        VehicleType vehicleType,
        BigDecimal distanceKm,
        FuelType fuelType,
        BigDecimal                amountUsed,
        BaseCost baseCost,
        BigDecimal                baseCostTotal,
        EnergyCost energyCost,
        BigDecimal                energyCostTotal,
        List<ServiceCost>     serviceCosts,
        List<AppliedReward>   appliedRewards,
        BigDecimal                subtotal
) {
    public CostsSummary {
        serviceCosts   = List.copyOf(serviceCosts);
        appliedRewards = List.copyOf(appliedRewards);
    }
}