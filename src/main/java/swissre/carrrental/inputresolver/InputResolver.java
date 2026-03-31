package swissre.carrrental.inputresolver;

import swissre.carrrental.costs.CostsRequest;
import swissre.carrrental.pricing.model.AdditionalService;
import swissre.carrrental.pricing.model.AdditionalServiceKey;
import swissre.carrrental.pricing.model.AdditionalServiceType;
import swissre.carrrental.pricing.service.AdditionalTypeService;
import swissre.carrrental.pricing.service.FuelTypeService;
import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.shared.model.VehicleType;
import swissre.carrrental.pricing.service.VehicleTypeService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InputResolver {

    private final FuelTypeService fuelTypeService;
    private final VehicleTypeService vehicleTypeService;
    private final AdditionalTypeService additionalTypeService;

    public InputResolver(FuelTypeService fuelTypeService, VehicleTypeService vehicleTypeService, AdditionalTypeService additionalTypeService) {
        this.fuelTypeService = fuelTypeService;
        this.vehicleTypeService = vehicleTypeService;
        this.additionalTypeService = additionalTypeService;
    }

    public CostsRequest Resolve(String input) {

        if (input == null || input.isBlank()) throw new InputResolverException("Input must not be blank");

        String[] parts = input.split(",");

        if (parts.length < 3)
            throw new InputResolverException("Input must contain at least vehicle type, distance and energy used. Got: " + input);

        // --- [0] vehicle type
        VehicleType vehicleType = vehicleTypeService.findByName(parts[0].trim()).orElseThrow(() -> new InputResolverException("Unknown vehicle type: '" + parts[0].trim() + "'" + ". Valid values: " + vehicleTypeService.allNames()));

        // --- [1] distance  e.g. "95 km"
        BigDecimal distanceKm = parseDistance(parts[1].trim());

        // --- [2] energy used  e.g. "20 kWh" or "5 liters"
        BigDecimal amountUsed = parseAmount(parts[2].trim());
        FuelType fuelType = resolveFuelType(parts[2].trim());

        // --- [3..n] optional additional services
        List<AdditionalService> additionalServices = new ArrayList<>();
        for (int i = 3; i < parts.length; i++) {
            additionalServices.add(parseAdditionalService(parts[i].trim()));
        }

        return new CostsRequest(vehicleType, distanceKm, amountUsed, fuelType, additionalServices);
    }

    // "95 km" → 95.0
    private BigDecimal parseDistance(String token) {
        try {
            String[] parts = token.split(" ");
            if (parts.length < 2 || !parts[1].equalsIgnoreCase("km"))
                throw new InputResolverException("Expected distance in km, got: '" + token + "'");
            return parsePositiveDecimal(parts[0], "distance");
        } catch (NumberFormatException e) {
            throw new InputResolverException("Invalid distance value: '" + token + "'");
        }
    }

    // "20 kWh" → 20.0  |  "5 liters" → 5.0
    private BigDecimal parseAmount(String token) {
        try {
            String[] parts = token.split(" ");
            if (parts.length < 2)
                throw new InputResolverException("Expected energy amount with unit, got: '" + token + "'");
            return parsePositiveDecimal(parts[0], "energy amount");
        } catch (NumberFormatException e) {
            throw new InputResolverException("Invalid energy amount: '" + token + "'");
        }
    }

    // fix 2 — extract unit from token before resolving fuel type
    // "20 kWh" → "kWh"  |  "5 liters" → "liters"
    private FuelType resolveFuelType(String token) {
        String[] parts = token.split(" ");
        if (parts.length < 2) throw new InputResolverException("Expected energy unit in: '" + token + "'");
        String unit = parts[1].trim();
        return fuelTypeService.findByName(unit).orElseThrow(() -> new InputResolverException("Invalid fuel type unit: '" + unit + "'"));
    }

    // "Motorway Vignette"            → MOTORWAY_DAY_VIGNETTE, quantity 1
    // "Gubrist Tunnel x3"            → GUBRIST_TUNNEL,        quantity 3
    // "City Congestion Fee (30 km)"  → CITY_CONGESTION,       quantity 30
    private AdditionalService parseAdditionalService(String token) {

        // "Gubrist Tunnel x3"                    → name="Gubrist Tunnel"      quantity=3
        // "City Congestion Fee (30 km city...)"  → name="City Congestion Fee" quantity=30.0

        Matcher xMatcher = Pattern.compile("^(.+?)\\s+x(\\d+)$", Pattern.CASE_INSENSITIVE).matcher(token);
        if (xMatcher.find()) {
            String name = xMatcher.group(1).trim();
            int quantity = Integer.parseInt(xMatcher.group(2));
            AdditionalServiceType serviceType = this.additionalTypeService.findAdditionalServiceTypeByName(name).orElseThrow(() -> new InputResolverException("Unknown additional service: '" + name + "'"));
            return new AdditionalService(serviceType).WithQuantity(quantity);
        }

        Matcher parenMatcher = Pattern.compile("^(.+?)\\s+\\((\\d+\\.?\\d*)\\s*km.*\\)$", Pattern.CASE_INSENSITIVE).matcher(token);
        if (parenMatcher.find()) {
            String name = parenMatcher.group(1).trim();
            int quantity = Integer.parseInt(parenMatcher.group(2));
            AdditionalServiceType serviceType = this.additionalTypeService.findAdditionalServiceTypeByName(name).orElseThrow(() -> new InputResolverException("Unknown additional service: '" + name + "'"));
            return new AdditionalService(serviceType).WithQuantity(quantity);
        }

        // no quantity pattern — flat fee, use name as-is e.g. "Motorway Vignette"
        AdditionalService additionalServiceType = this.additionalTypeService.findAdditionalServiceTypeByName(token.trim())
                .map(type -> new AdditionalService(type, 1))
                .orElseThrow(() -> new InputResolverException("Unknown additional service: '" + token + "'"));

        if (additionalServiceType.getType().key() == AdditionalServiceKey.GUBRIST_TUNNEL) {
            throw new InputResolverException("Gubrist Tunnel requires passage count e.g. 'Gubrist Tunnel x3', got: '" + token + "'");
        }

        return additionalServiceType;
    }


    private BigDecimal parsePositiveDecimal(String value, String fieldName) {
        try {
            BigDecimal parsed = new BigDecimal(value);
            if (parsed.compareTo(BigDecimal.ZERO) <= 0)
                throw new InputResolverException(fieldName + " must be positive, got: " + parsed);
            return parsed;
        } catch (NumberFormatException e) {
            throw new InputResolverException("Invalid " + fieldName + " value: '" + value + "'");
        }
    }

}
