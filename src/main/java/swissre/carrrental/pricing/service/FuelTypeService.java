package swissre.carrrental.pricing.service;

import swissre.carrrental.shared.model.FuelType;

import java.util.List;
import java.util.Optional;

public class FuelTypeService {
    private final List<FuelType> fuelTypes;

    public FuelTypeService(List<FuelType> fuelTypes) {
        this.fuelTypes = fuelTypes;
    }

    public Optional<FuelType> findByName(String token) {
        return this.fuelTypes.stream().filter(fuelType -> fuelType.unit().name().equals(token)).findFirst();
    }
}
