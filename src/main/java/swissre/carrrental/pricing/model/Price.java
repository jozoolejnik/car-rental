package swissre.carrrental.pricing.model;

public record Price(BaseCostsPrice baseCostsPrice, EnergyCostsPrice energyCostsPrice,
                    java.util.List<ServiceCost> serviceCosts) {

}
