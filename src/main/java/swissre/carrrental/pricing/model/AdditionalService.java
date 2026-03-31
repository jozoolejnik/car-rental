package swissre.carrrental.pricing.model;

public class AdditionalService {
    private final AdditionalServiceType type;
    private int quantity;

    public AdditionalService(AdditionalServiceType type) {
        this.type = type;
    }

    public AdditionalService(AdditionalServiceType type, int quantity) {
        this.type = type;
        this.quantity = quantity;
    }

    public AdditionalServiceType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public AdditionalService WithQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }
}
