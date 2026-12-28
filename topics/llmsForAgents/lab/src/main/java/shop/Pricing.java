package shop;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import static shop.Quote.Status.*;

@ApplicationScoped
public class Pricing {
    static final Map<String, BigDecimal> CATALOGUE = Map.of(
            "kurti", new BigDecimal("245.00"), "shirt", new BigDecimal("199.95"));

    @Tool("Draft a quote. Omit unknown arguments. Never guess a rate or quantity.")
    public Quote quote(
            @P(value = "Singular product, e.g. kurti or shirt", required = false) String item,
            @P(value = "Count as written, before conversion", required = false) Integer count,
            @P(value = "pieces for individual items, dozen or sets", required = false) String unit,
            @P(value = "Unit price explicitly stated by the buyer", required = false) BigDecimal claimedPrice) {
        if (item == null || !CATALOGUE.containsKey(item)) return Quote.unresolved(REVIEW_PRODUCT);
        if (count == null || count < 1 || count > 1000) return Quote.unresolved(ASK_QUANTITY);
        if (!"pieces".equals(unit) && !"dozen".equals(unit)) return Quote.unresolved(ASK_UNIT);
        var rate = CATALOGUE.get(item);
        if (claimedPrice != null && rate.compareTo(claimedPrice) != 0) return Quote.unresolved(REVIEW_PRICE);
        int pieces = "dozen".equals(unit) ? 12 * count : count;
        var subtotal = rate.multiply(BigDecimal.valueOf(pieces));
        var factor = pieces >= 24 ? new BigDecimal("0.95") : BigDecimal.ONE;
        var total = subtotal.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        return new Quote(DRAFT, pieces, total);
    }
}
