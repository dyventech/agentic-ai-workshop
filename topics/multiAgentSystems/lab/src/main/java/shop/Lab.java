package shop;

import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import java.util.*;
import static shop.Buyer.*;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject Buyer buyer;

    static List<Decision> compare(Offers offers, Buyer service) {
        String source = offers.source();
        var draft = service.propose(source);
        var packet = new Packet(source, draft);
        return List.of(draft, service.reconsider(packet), service.audit(packet));
    }

    static String effect(Choice expected, Choice draft, Choice reviewed) {
        if (draft == reviewed) return draft == expected ? "still correct" : "still wrong";
        if (draft == expected) return "regression";
        return reviewed == expected ? "correction" : "changed but still wrong";
    }

    @Override public int run(String... args) {
        String mode = args.length == 0 ? "live" : args[0];
        if (!Set.of("live", "stress", "change").contains(mode)) {
            System.err.println("Use live, stress or change.");
            return 2;
        }
        try {
            if (mode.equals("stress")) {
                var order = Offers.CASES.getFirst();
                String summary = "Both can supply 500 by Friday. A 95, B 101.";
                var draft = buyer.propose(summary);
                System.out.println("Initial decision: " + draft);
                System.out.println("Faulty summary: " + buyer.audit(new Packet(summary, draft)));
                System.out.println("Original offers: " + buyer.audit(new Packet(order.source(), draft)));
                return 0;
            }
            var cases = mode.equals("change") ? Offers.WEDNESDAY : Offers.CASES;
            System.out.println("Draft, self-check, reviewer");
            int[] correct = new int[3];
            long start = System.nanoTime();
            for (var offers : cases) {
                var decisions = compare(offers, buyer);
                System.out.println(offers.name() + " | expected " + offers.key() + " | Java " + offers.rule() + " | " + decisions);
                var draft = decisions.getFirst().choice();
                System.out.println("  Self-check: " + effect(offers.key(), draft, decisions.get(1).choice())
                        + " | Reviewer: " + effect(offers.key(), draft, decisions.get(2).choice()));
                for (int i = 0; i < decisions.size(); i++)
                    if (decisions.get(i).choice() == offers.key()) correct[i]++;
            }
            System.out.println("Correct choices out of " + cases.size() + ": " + Arrays.toString(correct));
            System.out.printf("Model requests planned: %d | elapsed: %d ms%n",
                    cases.size() * 3, (System.nanoTime() - start) / 1_000_000);
            return 0;
        } catch (RuntimeException e) {
            System.err.println("Incomplete comparison. Check llama.app, LLM_MODEL and the mapped decision. " + e.getClass().getSimpleName());
            return 1;
        }
    }
}
