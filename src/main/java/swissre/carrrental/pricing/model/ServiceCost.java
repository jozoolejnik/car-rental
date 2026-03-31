package swissre.carrrental.pricing.model;

import java.math.BigDecimal;

public class ServiceCost {

    private final AdditionalServiceType type;
    private final int                   quantityRequested;
    private final int                   quantityCharged;
    private final BigDecimal total;

    public ServiceCost(AdditionalServiceType type,
                       int quantityRequested, int quantityCharged,
                       BigDecimal total) {
        this.type              = type;
        this.quantityRequested = quantityRequested;
        this.quantityCharged   = quantityCharged;
        this.total             = total;
    }

    public AdditionalServiceType getType()              { return type; }
    public int                   getQuantityRequested() { return quantityRequested; }
    public int                   getQuantityCharged()   { return quantityCharged; }
    public BigDecimal                getTotal()             { return total; }

}
