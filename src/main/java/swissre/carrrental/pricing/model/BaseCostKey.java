package swissre.carrrental.pricing.model;

import swissre.carrrental.shared.model.VehicleType;

public record BaseCostKey(
        VehicleType vehicleType,
        RateTypeKey rateTypeKey
) {}
