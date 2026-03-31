package swissre.carrrental.pricing.service;

import swissre.carrrental.pricing.model.EnergyCost;
import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.pricing.model.EnergyCostsPrice;

import java.math.BigDecimal;
import java.util.List;

public class EnergyPricingService {

    private final List<EnergyCost> energyCosts;

    public EnergyPricingService(List<EnergyCost> energyCosts) {
        this.energyCosts = energyCosts;
    }

    public EnergyCostsPrice calculateEnergyCosts(BigDecimal amount, FuelType fuelType ) {
        EnergyCost energyCost = findEnergyCost(fuelType);
        BigDecimal costs = amount.multiply(energyCost.amount());

        return new EnergyCostsPrice(costs, energyCost);
    }

    private EnergyCost findEnergyCost(FuelType fuelType) {
        return energyCosts.stream()
                .filter(e -> e.fuelType().key() == fuelType.key())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No energy cost configured for: " + fuelType.key()));
    }
}
