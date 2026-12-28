package shop;

import dev.langchain4j.service.*;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.ToolBox;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@RegisterAiService(maxToolCallingRoundTrips = 2)
public interface Quoter {
    @SystemMessage("""
            Quote in INR. Kurti 245.00 and shirt 199.95 per piece. Convert dozens to pieces.
            Discount 5% from 24 pieces. Round the final total half up to two decimals.
            Return DRAFT with pieces and total. For unknown quantity use ASK_QUANTITY,
            sets without a conversion ASK_UNIT, unknown product REVIEW_PRODUCT,
            conflicting rate REVIEW_PRICE. Leave pieces and total null unless DRAFT.
            """)
    Quote plain(@MemoryId String id, @UserMessage String message);

    @ToolBox(Pricing.class)
    @SystemMessage("Call quote once. Return its status, pieces and total unchanged. Preserve nulls.")
    Result<Quote> withTool(@MemoryId String id, @UserMessage String message);
}
