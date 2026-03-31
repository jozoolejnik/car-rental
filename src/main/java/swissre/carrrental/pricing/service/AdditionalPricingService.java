package swissre.carrrental.pricing.service;

import swissre.carrrental.pricing.model.AdditionalService;
import swissre.carrrental.pricing.model.AdditionalServiceType;
import swissre.carrrental.pricing.model.ServiceCost;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class AdditionalPricingService {

    private final List<AdditionalServiceType> additionalServiceTypes;

    public AdditionalPricingService(List<AdditionalServiceType> additionalServiceTypes) {
        this.additionalServiceTypes = additionalServiceTypes;
    }

    public List<ServiceCost> calculateServiceCosts(List<AdditionalService> additionalServices) {
        return additionalServices.stream()
                .map(this::calculateServiceCost)
                .toList();
    }

    private ServiceCost calculateServiceCost(AdditionalService service) {
        int requested = service.getQuantity();
        int charged = switch (service.getType().key()) {
            case GUBRIST_TUNNEL -> Math.min(requested, 2);
            case MOTORWAY_DAY_VIGNETTE -> 1;
            case CITY_CONGESTION -> requested;
        };
        BigDecimal total = BigDecimal.valueOf(charged).multiply(service.getType().price());
        return new ServiceCost(service.getType(), requested, charged, total);
    }

    public Optional<AdditionalServiceType> findAdditionalServiceTypeByName(String name) {
        return this.additionalServiceTypes.stream()
                .filter(s -> s.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
