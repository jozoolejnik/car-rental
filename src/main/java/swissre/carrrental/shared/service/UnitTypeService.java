package swissre.carrrental.shared.service;

import swissre.carrrental.shared.model.UnitType;

import java.util.List;
import java.util.Optional;

public class UnitTypeService {

    private final List<UnitType> unitTypes;

    public UnitTypeService(List<UnitType> unitTypes) {
        this.unitTypes = unitTypes;
    }

    public Optional<UnitType> FindByName(String name) {
        return unitTypes.stream().filter(unitType ->  unitType.name().equals(name)).findFirst();
    }
}
