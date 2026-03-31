package swissre.carrrental.pricing.model;

import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.shared.model.UnitType;

import java.math.BigDecimal;

public record EnergyCost(FuelType fuelType, BigDecimal amount, UnitType unitType) {

}
