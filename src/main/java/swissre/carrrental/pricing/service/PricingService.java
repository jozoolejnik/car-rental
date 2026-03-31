package swissre.carrrental.pricing.service;

import swissre.carrrental.pricing.PricingRequest;
import swissre.carrrental.pricing.model.Price;

public interface PricingService {

    Price calculatePrice(PricingRequest request);


}
