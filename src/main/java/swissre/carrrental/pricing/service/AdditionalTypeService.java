package swissre.carrrental.pricing.service;

import swissre.carrrental.pricing.model.AdditionalServiceType;

import java.util.List;
import java.util.Optional;

public class AdditionalTypeService {

    private final List<AdditionalServiceType> additionalServiceTypes;

    public AdditionalTypeService(List<AdditionalServiceType> additionalServiceTypes) {
        this.additionalServiceTypes = additionalServiceTypes;
    }

    public Optional<AdditionalServiceType> findAdditionalServiceTypeByName(String name) {
        return additionalServiceTypes.stream()
                .filter(s -> s.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
