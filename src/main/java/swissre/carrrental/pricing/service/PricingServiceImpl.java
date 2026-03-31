package swissre.carrrental.pricing.service;

import swissre.carrrental.pricing.PricingRequest;
import swissre.carrrental.pricing.model.BaseCostsPrice;
import swissre.carrrental.pricing.model.EnergyCostsPrice;
import swissre.carrrental.pricing.model.Price;
import swissre.carrrental.pricing.model.ServiceCost;

import java.util.List;

public class PricingServiceImpl implements PricingService {

    private final AdditionalPricingService additionalPricingService;
    private final BaseCostsPricingService baseCostsPricingService;
    private final EnergyPricingService energyPricingService;

    public PricingServiceImpl(AdditionalPricingService additionalPricingService, BaseCostsPricingService baseCostsPricingService, EnergyPricingService energyPricingService) {
        this.additionalPricingService = additionalPricingService;
        this.baseCostsPricingService = baseCostsPricingService;
        this.energyPricingService = energyPricingService;
    }

    public Price calculatePrice(PricingRequest request) {
        BaseCostsPrice baseCostsPrice = this.baseCostsPricingService.calculateBaseCosts(request.distanceKm(), request.vehicleType());

        EnergyCostsPrice energyCostsPrice = this.energyPricingService.calculateEnergyCosts(request.amountUsed(), request.fuelType());

        List<ServiceCost> serviceCosts = this.additionalPricingService.calculateServiceCosts(request.additionalServices());

        return new Price(baseCostsPrice, energyCostsPrice, serviceCosts);
    }
}
