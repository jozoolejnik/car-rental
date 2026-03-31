package swissre.carrrental.pricing.model;

import swissre.carrrental.shared.model.VehicleType;

import java.math.BigDecimal;

public final class BaseCost {

    private final VehicleType vehicleType;
    private final BigDecimal amount;
    private final RateType rateType;
    private final BaseCostKey key;

    public BaseCost(VehicleType vehicleType, BigDecimal amount, RateType rateType) {
        this.vehicleType = vehicleType;
        this.amount = amount;
        this.rateType = rateType;
        this.key = new BaseCostKey(vehicleType, rateType.key());
    }

    // getters
    public VehicleType getVehicleType() { return vehicleType; }
    public BigDecimal getAmount() { return amount; }
    public RateType getRateType() { return rateType; }
    public BaseCostKey getKey() { return key; }
}
