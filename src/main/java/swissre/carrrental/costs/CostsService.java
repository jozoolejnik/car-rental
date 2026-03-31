package swissre.carrrental.costs;

import swissre.carrrental.pricing.PricingRequest;
import swissre.carrrental.pricing.model.Price;
import swissre.carrrental.pricing.model.ServiceCost;
import swissre.carrrental.pricing.service.PricingService;
import swissre.carrrental.rewards.model.AppliedReward;
import swissre.carrrental.rewards.service.RewardsService;

import java.math.BigDecimal;
import java.util.List;

public class CostsService {


    private final PricingService pricingService;
    private final RewardsService rewardsService;

    public CostsService(PricingService pricingService, RewardsService rewardsService) {
        this.pricingService = pricingService;
        this.rewardsService = rewardsService;
    }

    public DailySummary calculateDailySummary(List<CostsRequest> inputs) {
        List<CostsSummary> summaries = inputs.stream()
                .map(this::calculateCosts)
                .toList();

        BigDecimal grandTotal =
                summaries.stream().map(CostsSummary::subtotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DailySummary(summaries, grandTotal);
    }

    public CostsSummary calculateCosts(CostsRequest input) {

        Price price = this.pricingService.calculatePrice(new PricingRequest(input.vehicleType(), input.distanceKm(), input.amountUsed(), input.fuelType(), input.additionalServices()));
        List<AppliedReward> appliedRewards = this.rewardsService.calculateRewards(input.amountUsed(), input.distanceKm(), input.vehicleType());


        BigDecimal subtotal = price.baseCostsPrice().amount().add(price.energyCostsPrice().amount())
                .add(price.serviceCosts().stream()
                        .map(ServiceCost::getTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .subtract(appliedRewards.stream()
                        .map(AppliedReward::discount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));

        return new CostsSummary(
                input.vehicleType(),
                input.distanceKm(),
                input.fuelType(),
                input.amountUsed(),
                price.baseCostsPrice().baseCost(),
                price.baseCostsPrice().amount(),
                price.energyCostsPrice().energyCost(),
                price.energyCostsPrice().amount(),
                price.serviceCosts(),
                appliedRewards,
                subtotal
        );
    }


}