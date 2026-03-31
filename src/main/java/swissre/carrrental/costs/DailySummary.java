package swissre.carrrental.costs;

import java.math.BigDecimal;
import java.util.List;

public record DailySummary(
        List<CostsSummary> costSummaries,
        BigDecimal grandTotal
) {
    public DailySummary {
        costSummaries = List.copyOf(costSummaries);
    }
}
