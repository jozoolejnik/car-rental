package swissre.carrrental.pricing;

import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.pricing.model.AdditionalService;
import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;
import java.util.List;

public record PricingRequest(VehicleType vehicleType, BigDecimal distanceKm, BigDecimal amountUsed, FuelType fuelType, List<AdditionalService> additionalServices) {
}
