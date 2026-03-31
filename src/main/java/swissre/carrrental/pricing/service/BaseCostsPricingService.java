package swissre.carrrental.pricing.service;

import swissre.carrrental.pricing.model.BaseCost;
import swissre.carrrental.shared.model.VehicleType;
import swissre.carrrental.pricing.model.BaseCostKey;
import swissre.carrrental.pricing.model.BaseCostsPrice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static swissre.carrrental.pricing.model.RateTypeKey.PER_KM;

public class BaseCostsPricingService {

    private final Map<BaseCostKey, BaseCost> baseCosts;

    public BaseCostsPricingService(List<BaseCost> baseCosts) {
        this.baseCosts = baseCosts.stream()
                .collect(Collectors.toUnmodifiableMap(
                        BaseCost::getKey,
                        Function.identity()
                ));
    }


    public BaseCostsPrice calculateBaseCosts(BigDecimal distanceKm, VehicleType vehicleType) {

        if (distanceKm == null) {
            throw new IllegalArgumentException("distanceKm cannot be null");
        }

        if (vehicleType == null) {
            throw new IllegalArgumentException("vehicleType cannot be null");
        }

        BaseCost baseCostConfig = baseCosts.get(new BaseCostKey(vehicleType, PER_KM));

        if (baseCostConfig == null) {
            throw new IllegalArgumentException(
                    "No base cost configured for vehicle type: " + vehicleType
            );
        }

        BigDecimal amount = baseCostConfig.getAmount().multiply(distanceKm);
        return new BaseCostsPrice(amount, baseCostConfig);
    }

}
