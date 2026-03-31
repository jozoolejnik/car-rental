package swissre.carrrental.costs;

import swissre.carrrental.pricing.model.AdditionalService;
import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;
import java.util.List;

public record CostsRequest(VehicleType vehicleType, BigDecimal distanceKm, BigDecimal amountUsed, FuelType fuelType,
                           List<AdditionalService> additionalServices) {
}
