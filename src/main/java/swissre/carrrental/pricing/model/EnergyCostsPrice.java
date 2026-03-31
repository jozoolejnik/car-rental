package swissre.carrrental.pricing.model;

import java.math.BigDecimal;

public record EnergyCostsPrice(BigDecimal amount, EnergyCost energyCost) {
}
