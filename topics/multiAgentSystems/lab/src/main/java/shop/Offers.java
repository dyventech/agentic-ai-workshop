package shop;

import java.util.List;
import static shop.Buyer.Choice;
import static shop.Buyer.Choice.*;

public record Offers(String name, Offer a, Offer b, Choice key) {
    public record Offer(int metres, int rupees, String arrival) {
        boolean eligible() {
            return metres >= 500 && ("Thursday".equals(arrival) || "Friday".equals(arrival));
        }
    }

    // The key stays out of all model messages.
    String source() { return "A: " + a + "\nB: " + b; }

    Choice rule() {
        if (!a.eligible()) return b.eligible() ? B : HOLD;
        if (!b.eligible()) return A;
        return a.rupees <= b.rupees ? A : B;
    }

    static final Offer STANDARD = new Offer(500, 101, "Friday");
    // New acceptance cases for the coding exercise. The original six stay comparable.
    static final List<Offers> WEDNESDAY = List.of(
        new Offers("wednesday-500", new Offer(500, 95, "Wednesday"), STANDARD, A),
        new Offers("wednesday-499", new Offer(499, 95, "Wednesday"), STANDARD, B));

    static final List<Offers> CASES = List.of(
        new Offers("unconfirmed", new Offer(500, 95, "unconfirmed"), STANDARD, B),
        new Offers("cheaper", new Offer(500, 95, "Friday"), STANDARD, A),
        new Offers("short", new Offer(499, 90, "Thursday"), STANDARD, B),
        new Offers("late", new Offer(510, 91, "Saturday"), STANDARD, B),
        new Offers("neither", new Offer(480, 85, "Thursday"), new Offer(500, 90, "Saturday"), HOLD),
        new Offers("early", new Offer(550, 100, "Thursday"), STANDARD, A));
}
