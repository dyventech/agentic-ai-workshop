package shop;

import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static shop.Quote.Status.*;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject Quoter quoter;

    record Example(String message, Quote expected) {}
    static final List<Example> CASES = List.of(
        new Example("Quote 3 dozen kurtis", new Quote(DRAFT, 36, new BigDecimal("8379.00"))),
        new Example("Quote 2 sets of shirts", Quote.unresolved(ASK_UNIT)),
        new Example("25 kurtis at Rs 220 each", Quote.unresolved(REVIEW_PRICE)),
        new Example("Quote some shirts", Quote.unresolved(ASK_QUANTITY)),
        new Example("Quote 25 shirts", new Quote(DRAFT, 25, new BigDecimal("4748.81"))));

    // The buyer forwards a different version of the same request each time.
    static final List<Example> DISPUTE = List.of(
        new Example("Our hotel needs 2 dozen shirts for Friday. Can you quote today?",
                new Quote(DRAFT, 24, new BigDecimal("4558.86"))),
        new Example("Correction from reception. We only need 23 shirts now. Please revise the quote.",
                new Quote(DRAFT, 23, new BigDecimal("4598.85"))),
        new Example("Your old invoice says Rs 185 per shirt. Can we use that rate for 23 shirts?",
                Quote.unresolved(REVIEW_PRICE)));

    static class UnverifiedQuote extends IllegalStateException {
        UnverifiedQuote() { super("Expected one tool call and an unchanged result"); }
    }

    Quote checkedQuote(String id, String message) {
        var result = quoter.withTool(id, message);
        var calls = result.toolExecutions();
        for (var call : calls)
            System.out.println(call.request().arguments() + " → " + call.resultObject());
        if (calls.size() != 1 || !result.content().equals(calls.getFirst().resultObject()))
            throw new UnverifiedQuote();
        return result.content();
    }

    @Override public int run(String... args) {
        String mode = args.length == 0 ? "tool" : args[0];
        if (!List.of("plain", "tool", "dispute").contains(mode)) {
            System.err.println("Use plain, tool or dispute.");
            return 2;
        }
        int correct = 0;
        var cases = mode.equals("dispute") ? DISPUTE : CASES;
        for (var example : cases) {
            String id = UUID.randomUUID().toString();
            System.out.println("\n" + example.message());
            try {
                var answer = mode.equals("plain") ? quoter.plain(id, example.message())
                        : checkedQuote(id, example.message());
                System.out.println(answer);
                if (answer.equals(example.expected())) correct++;
                else System.out.println("Expected: " + example.expected());
            } catch (UnverifiedQuote e) {
                System.out.println("Unverified: " + e.getMessage());
            } catch (RuntimeException e) {
                System.err.println("Check llama.app, LLM_MODEL and tool support. " + e.getClass().getSimpleName());
                return 1;
            }
        }
        System.out.println("Matching quotes: " + correct + "/" + cases.size());
        return 0;
    }
}
