package swissre.carrrental;

import swissre.carrrental.application.Application;
import swissre.carrrental.costs.CostsRequest;
import swissre.carrrental.costs.DailySummary;
import swissre.carrrental.pricing.model.*;
import swissre.carrrental.rewards.model.Reward;
import swissre.carrrental.rewards.model.RewardCondition;
import swissre.carrrental.rewards.model.RewardConditionKey;
import swissre.carrrental.rewards.model.RewardKey;
import swissre.carrrental.shared.model.FuelType;
import swissre.carrrental.shared.model.FuelTypeKey;
import swissre.carrrental.shared.model.*;

import java.math.BigDecimal;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        Application app = InitializeApplication();

        List<String> inputLines = List.of(
                "E-Van, 95 km, 20 kWh, Motorway Vignette, Gubrist Tunnel x3",
                "Compact Van, 40 km, 5 liters",
                "Large Van, 180 km, 15 liters, City Congestion Fee (30 km city driving)"
        );

        System.out.println("Processing input: " + inputLines);

        List<CostsRequest> inputs = inputLines.stream().map(
                value -> app.getInputResolver().Resolve(value)
        ).toList();

        DailySummary dailyCosts = app.getCostService().calculateDailySummary(inputs);


        System.out.println(dailyCosts);
    }

    public static Application InitializeApplication() {
        UnitType liters = new UnitType(UnitTypeKey.LITERS, "liters");
        UnitType kwh = new UnitType(UnitTypeKey.KWH, "kWh");

        FuelType petrol = new FuelType(FuelTypeKey.PETROL, liters);
        FuelType electric = new FuelType(FuelTypeKey.ELECTRIC, kwh);


        VehicleType compactVan = new VehicleType(VehicleTypeKey.COMPACT_VAN, "Compact Van", petrol);
        VehicleType largeVan = new VehicleType(VehicleTypeKey.LARGE_VAN, "Large Van", petrol);
        VehicleType eVan = new VehicleType(VehicleTypeKey.E_VAN, "E-Van", electric);

        RateType flat = new RateType(RateTypeKey.FLAT, "Flat");
        RateType perKm = new RateType(RateTypeKey.PER_KM, "Per KM");
        RateType perPassage = new RateType(RateTypeKey.PER_PASSAGE, "Per passage");

        BaseCost compactVanCost = new BaseCost(compactVan, BigDecimal.valueOf(0.82), perKm);
        BaseCost largeVanCost = new BaseCost(largeVan, BigDecimal.valueOf(1.05), perKm);
        BaseCost eVanCost = new BaseCost(eVan, BigDecimal.valueOf(0.68), perKm);

        EnergyCost petrolCost = new EnergyCost(petrol, BigDecimal.valueOf(1.95), liters);
        EnergyCost electricCost = new EnergyCost(electric, BigDecimal.valueOf(0.30), kwh);

        AdditionalServiceType motorwayVignette = new AdditionalServiceType(AdditionalServiceKey.MOTORWAY_DAY_VIGNETTE, BigDecimal.valueOf(9.00), flat, "Motorway Vignette");
        AdditionalServiceType gubristTunnel = new AdditionalServiceType(AdditionalServiceKey.GUBRIST_TUNNEL, BigDecimal.valueOf(2.50), perPassage, "Gubrist Tunnel");
        AdditionalServiceType cityCongestion = new AdditionalServiceType(AdditionalServiceKey.CITY_CONGESTION, BigDecimal.valueOf(1.00), perKm, "City Congestion Fee");


        RewardCondition minDistance = new RewardCondition(RewardConditionKey.MIN_DISTANCE_KM, BigDecimal.valueOf(80.0));
        RewardCondition maxKwh = new RewardCondition(RewardConditionKey.MAX_KWH_PER_100KM, BigDecimal.valueOf(22.0));

        Reward ecoBonus = new Reward(
                RewardKey.EVAN_ECO_BONUS,
                BigDecimal.valueOf(10.00),
                eVan,
                List.of(minDistance, maxKwh)
        );

        return new Application(
                List.of(liters, kwh),
                List.of(petrol, electric),
                List.of(compactVan, largeVan, eVan),
                List.of(flat, perKm, perPassage),
                List.of(compactVanCost, largeVanCost, eVanCost),
                List.of(petrolCost, electricCost),
                List.of(motorwayVignette, gubristTunnel, cityCongestion),
                List.of(minDistance, maxKwh),
                List.of(ecoBonus)
        );
    }
}