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
        if (!List.of("plain", "tool").contains(mode)) {
            System.err.println("Use plain or tool.");
            return 2;
        }
        int correct = 0;
        for (var example : CASES) {
            String id = UUID.randomUUID().toString();
            System.out.println("\n" + example.message());
            try {
                var answer = mode.equals("tool") ? checkedQuote(id, example.message())
                        : quoter.plain(id, example.message());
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
        System.out.println("Matching quotes: " + correct + "/" + CASES.size());
        return 0;
    }
}
