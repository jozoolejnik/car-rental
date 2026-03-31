package swissre.carrrental.pricing.model;

import java.math.BigDecimal;

public record AdditionalServiceType(AdditionalServiceKey key, BigDecimal price, RateType rateType, String name) {
}
