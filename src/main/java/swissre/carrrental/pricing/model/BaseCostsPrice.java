package swissre.carrrental.pricing.model;

import java.math.BigDecimal;

public record BaseCostsPrice(BigDecimal amount, BaseCost baseCost) {
}
