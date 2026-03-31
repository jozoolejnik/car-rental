package swissre.carrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import swissre.carrrental.application.Application;
import swissre.carrrental.costs.CostsRequest;
import swissre.carrrental.costs.CostsSummary;
import swissre.carrrental.costs.DailySummary;
import swissre.carrrental.pricing.model.AdditionalServiceKey;
import swissre.carrrental.shared.model.FuelTypeKey;
import swissre.carrrental.pricing.model.ServiceCost;
import swissre.carrrental.shared.model.VehicleTypeKey;
import swissre.carrrental.costs.CostsService;
import swissre.carrrental.inputresolver.InputResolverException;
import swissre.carrrental.inputresolver.InputResolver;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static swissre.carrrental.Main.InitializeApplication;

class InputResolverServiceTest {

    private InputResolver resolver;
    private CostsService costsService;

    @BeforeEach
    void setUp() {
        Application app = InitializeApplication();

        resolver = app.getInputResolver();
        costsService = app.getCostService();
    }

    // -------------------------------------------------------------------------
    // InputResolverService — happy path
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("E-Van: resolves vehicle type, distance, energy, and two services")
    void eVanFullInput() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh, Motorway Vignette, Gubrist Tunnel x3");

        assertEquals(VehicleTypeKey.E_VAN, input.vehicleType().key());
        assertEquals(BigDecimal.valueOf(95), input.distanceKm());
        assertEquals(BigDecimal.valueOf(20), input.amountUsed());
        assertEquals(FuelTypeKey.ELECTRIC, input.fuelType().key());
        assertEquals(2, input.additionalServices().size());
        assertEquals(AdditionalServiceKey.MOTORWAY_DAY_VIGNETTE, input.additionalServices().get(0).getType().key());
        assertEquals(AdditionalServiceKey.GUBRIST_TUNNEL, input.additionalServices().get(1).getType().key());
        assertEquals(3, input.additionalServices().get(1).getQuantity());
    }

    @Test
    @DisplayName("Compact Van: resolves vehicle type, distance, energy, no services")
    void compactVanNoServices() {
        CostsRequest input = resolver.Resolve("Compact Van, 40 km, 5 liters");

        assertEquals(VehicleTypeKey.COMPACT_VAN, input.vehicleType().key());
        assertEquals(BigDecimal.valueOf(40), input.distanceKm());
        assertEquals(BigDecimal.valueOf(5), input.amountUsed());
        assertEquals(FuelTypeKey.PETROL, input.fuelType().key());
        assertTrue(input.additionalServices().isEmpty());
    }

    @Test
    @DisplayName("Large Van: resolves city congestion fee with city km")
    void largeVanCityCongestion() {
        CostsRequest input = resolver.Resolve("Large Van, 180 km, 15 liters, City Congestion Fee (30 km city driving)");

        assertEquals(VehicleTypeKey.LARGE_VAN, input.vehicleType().key());
        assertEquals(BigDecimal.valueOf(180), input.distanceKm());
        assertEquals(BigDecimal.valueOf(15), input.amountUsed());
        assertEquals(1, input.additionalServices().size());
        assertEquals(AdditionalServiceKey.CITY_CONGESTION, input.additionalServices().get(0).getType().key());
        assertEquals(30, input.additionalServices().get(0).getQuantity());
    }

    // -------------------------------------------------------------------------
    // InputResolverService — validation failures
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("throws on null input")
    void throwsOnNull() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve(null));
    }

    @Test
    @DisplayName("throws on blank input")
    void throwsOnBlank() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("  "));
    }

    @Test
    @DisplayName("throws on unknown vehicle type")
    void throwsOnUnknownVehicleType() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("Rocket Ship, 100 km, 10 liters"));
    }

    @Test
    @DisplayName("throws on missing energy field")
    void throwsOnMissingFields() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("Compact Van, 40 km"));
    }

    @Test
    @DisplayName("throws on invalid distance — not a number")
    void throwsOnInvalidDistance() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("Compact Van, abc km, 5 liters"));
    }

    @Test
    @DisplayName("throws on invalid distance unit")
    void throwsOnInvalidDistanceUnit() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("Compact Van, 40 miles, 5 liters"));
    }

    @Test
    @DisplayName("throws on negative distance")
    void throwsOnNegativeDistance() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("Compact Van, -40 km, 5 liters"));
    }

    @Test
    @DisplayName("throws on unknown additional service")
    void throwsOnUnknownService() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("Compact Van, 40 km, 5 liters, Unknown Service"));
    }

    @Test
    @DisplayName("throws on Gubrist Tunnel missing passage count")
    void throwsOnGubristMissingPassageCount() {
        assertThrows(InputResolverException.class, () -> resolver.Resolve("E-Van, 95 km, 20 kWh, Gubrist Tunnel"));
    }

    // -------------------------------------------------------------------------
    // CostService — base costs
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Compact Van: base cost = 40 km x CHF 0.82 = CHF 32.80")
    void compactVanBaseCost() {
        CostsRequest input = resolver.Resolve("Compact Van, 40 km, 5 liters");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(32.80).compareTo(summary.baseCostTotal()));
    }

    @Test
    @DisplayName("Large Van: base cost = 180 km x CHF 1.05 = CHF 189.00")
    void largeVanBaseCost() {
        CostsRequest input = resolver.Resolve("Large Van, 180 km, 15 liters");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(189.00).compareTo(summary.baseCostTotal()));
    }

    @Test
    @DisplayName("E-Van: base cost = 95 km x CHF 0.68 = CHF 64.60")
    void eVanBaseCost() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(64.60).compareTo(summary.baseCostTotal()));
    }

    // -------------------------------------------------------------------------
    // CostService — energy costs
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Compact Van: energy cost = 5 liters x CHF 1.95 = CHF 9.75")
    void compactVanEnergyCost() {
        CostsRequest input = resolver.Resolve("Compact Van, 40 km, 5 liters");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(9.75).compareTo(summary.energyCostTotal()));
    }

    @Test
    @DisplayName("E-Van: energy cost = 20 kWh x CHF 0.30 = CHF 6.00")
    void eVanEnergyCost() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(6.00).compareTo(summary.energyCostTotal()));
    }

    // -------------------------------------------------------------------------
    // CostService — additional services
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Motorway Vignette: flat CHF 9.00")
    void motorwayVignette() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh, Motorway Vignette");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(9.00).compareTo(summary.serviceCosts().get(0).getTotal()));
    }

    @Test
    @DisplayName("Gubrist Tunnel x3: only 2 charged, 1 free = CHF 5.00")
    void gubristTunnelCapped() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh, Gubrist Tunnel x3");
        CostsSummary summary = costsService.calculateCosts(input);
        ServiceCost cost = summary.serviceCosts().get(0);

        assertEquals(3, cost.getQuantityRequested());
        assertEquals(2, cost.getQuantityCharged());
        assertEquals(0, BigDecimal.valueOf(5.00).compareTo(cost.getTotal()));
    }

    @Test
    @DisplayName("Gubrist Tunnel x1: 1 charged = CHF 2.50")
    void gubristTunnelOne() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh, Gubrist Tunnel x1");
        CostsSummary summary = costsService.calculateCosts(input);
        ServiceCost cost = summary.serviceCosts().get(0);

        assertEquals(1, cost.getQuantityRequested());
        assertEquals(1, cost.getQuantityCharged());
        assertEquals(0, BigDecimal.valueOf(2.50).compareTo(cost.getTotal()));
    }

    @Test
    @DisplayName("City Congestion Fee 30 km: 30 x CHF 1.00 = CHF 30.00")
    void cityCongestionFee() {
        CostsRequest input = resolver.Resolve("Large Van, 180 km, 15 liters, City Congestion Fee (30 km city driving)");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(30.00).compareTo(summary.serviceCosts().get(0).getTotal()));
    }

    // -------------------------------------------------------------------------
    // CostService — eco bonus
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("E-Van eco-bonus applied: >80 km and <22 kWh/100km")
    void ecoBonusApplied() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(1, summary.appliedRewards().size());
        assertEquals(0, BigDecimal.valueOf(10.00).compareTo(summary.appliedRewards().get(0).discount()));
    }

    @Test
    @DisplayName("E-Van eco-bonus not applied: >80 km but consumption too high")
    void ecoBonusNotAppliedHighConsumption() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 25 kWh");
        CostsSummary summary = costsService.calculateCosts(input);

        assertTrue(summary.appliedRewards().isEmpty());
    }

    @Test
    @DisplayName("E-Van eco-bonus not applied: <22 kWh/100km but distance too short")
    void ecoBonusNotAppliedShortDistance() {
        CostsRequest input = resolver.Resolve("E-Van, 50 km, 10 kWh");
        CostsSummary summary = costsService.calculateCosts(input);

        assertTrue(summary.appliedRewards().isEmpty());
    }

    @Test
    @DisplayName("Compact Van never gets eco-bonus")
    void compactVanNoEcoBonus() {
        CostsRequest input = resolver.Resolve("Compact Van, 95 km, 5 liters");
        CostsSummary summary = costsService.calculateCosts(input);

        assertTrue(summary.appliedRewards().isEmpty());
    }

    // -------------------------------------------------------------------------
    // CostService — subtotals
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Compact Van subtotal: 32.80 + 9.75 = CHF 42.55")
    void compactVanSubtotal() {
        CostsRequest input = resolver.Resolve("Compact Van, 40 km, 5 liters");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(42.55).compareTo(summary.subtotal()));
    }

    @Test
    @DisplayName("Large Van subtotal: 189.00 + 29.25 + 30.00 = CHF 248.25")
    void largeVanSubtotal() {
        CostsRequest input = resolver.Resolve("Large Van, 180 km, 15 liters, City Congestion Fee (30 km city driving)");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(248.25).compareTo(summary.subtotal()));
    }

    @Test
    @DisplayName("E-Van subtotal: 64.60 + 6.00 + 9.00 + 5.00 - 10.00 = CHF 74.60")
    void eVanSubtotal() {
        CostsRequest input = resolver.Resolve("E-Van, 95 km, 20 kWh, Motorway Vignette, Gubrist Tunnel x3");
        CostsSummary summary = costsService.calculateCosts(input);

        assertEquals(0, BigDecimal.valueOf(74.60).compareTo(summary.subtotal()));
    }

    // -------------------------------------------------------------------------
    // DailySummary — grand total
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Grand total across all three spec examples = CHF 365.40")
    void grandTotal() {
        List<CostsRequest> inputs = List.of(
                resolver.Resolve("E-Van, 95 km, 20 kWh, Motorway Vignette, Gubrist Tunnel x3"),
                resolver.Resolve("Compact Van, 40 km, 5 liters"),
                resolver.Resolve("Large Van, 180 km, 15 liters, City Congestion Fee (30 km city driving)")
        );

        DailySummary summary = costsService.calculateDailySummary(inputs);

        assertEquals(3, summary.costSummaries().size());
        assertEquals(0, BigDecimal.valueOf(365.40).compareTo(summary.grandTotal()));
    }
}