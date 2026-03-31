package swissre.carrrental.application;

import swissre.carrrental.costs.CostsService;
import swissre.carrrental.inputresolver.InputResolver;
import swissre.carrrental.pricing.model.AdditionalServiceType;
import swissre.carrrental.pricing.model.BaseCost;
import swissre.carrrental.pricing.model.EnergyCost;
import swissre.carrrental.pricing.model.RateType;
import swissre.carrrental.pricing.service.*;
import swissre.carrrental.rewards.model.Reward;
import swissre.carrrental.rewards.model.RewardCondition;
import swissre.carrrental.rewards.service.RewardsServiceImpl;
import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.shared.model.UnitType;
import swissre.carrrental.shared.model.VehicleType;

import java.util.List;

public class Application {
    private final AdditionalTypeService additionalTypeService;
    private final FuelTypeService fuelTypeService;
    private final VehicleTypeService vehicleTypeService;
    private final CostsService costsService;
    private final InputResolver inputResolver;
    private final AdditionalPricingService additionalPricingService;
    private final BaseCostsPricingService baseCostsPricingService;
    private final EnergyPricingService energyPricingService;
    private final PricingServiceImpl pricingService;
    private final RewardsServiceImpl rewardsService;

    public Application(
            List<UnitType> unitTypes,
            List<FuelType> fuelTypes,
            List<VehicleType> vehicleTypes,
            List<RateType> rateTypes,
            List<BaseCost> baseCosts,
            List<EnergyCost> energyCosts,
            List<AdditionalServiceType> additionalServiceTypes,
            List<RewardCondition> rewardConditions,
            List<Reward> rewards
    ) {
        this.additionalTypeService = new AdditionalTypeService(additionalServiceTypes);
        this.fuelTypeService = new FuelTypeService(fuelTypes);
        this.vehicleTypeService = new VehicleTypeService(vehicleTypes);
        this.rewardsService = new RewardsServiceImpl(rewards);

        this.additionalPricingService = new AdditionalPricingService(additionalServiceTypes);
        this.baseCostsPricingService = new BaseCostsPricingService(baseCosts);
        this.energyPricingService = new EnergyPricingService(energyCosts);

        this.pricingService = new PricingServiceImpl(additionalPricingService, baseCostsPricingService, energyPricingService);
        this.costsService = new CostsService(pricingService, rewardsService);
        this.inputResolver = new InputResolver(this.fuelTypeService, this.vehicleTypeService, this.additionalTypeService);
    }

    public InputResolver getInputResolver() {
        return this.inputResolver;
    }

    public CostsService getCostService() {
        return this.costsService;
    }

    public AdditionalTypeService getAdditionalTypeService() {
        return this.additionalTypeService;
    }

}