package swissre.carrrental.pricing.service;

import swissre.carrrental.shared.model.VehicleType;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class VehicleTypeService {
    private final List<VehicleType> vehicleTypes;

    public VehicleTypeService(List<VehicleType> vehicleTypes) {
        this.vehicleTypes = vehicleTypes;
    }

    public Optional<VehicleType> findByName(String name) {
        return vehicleTypes.stream().filter(vehicleType -> vehicleType.name().equals(name)).findFirst();
    }

    public String allNames() {
        return this.vehicleTypes.stream().map(VehicleType::name).collect(Collectors.joining());
    }
}
