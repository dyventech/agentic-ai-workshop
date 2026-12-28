package shop;

import java.util.*;
import java.util.function.Function;
import static shop.Dispatcher.Action;
import static shop.Dispatcher.Action.*;

public class Desk {
    enum Weather { COVER, DRY_PLAN, REVIEW, TIMEOUT }
    enum Status { DRAFT, HANDOFF, UNAVAILABLE }

    // A fixed Friday delivery window in Surat. Age in hours, rain in percent.
    record Forecast(int age, int rain) {
        Weather advice() {
            if (age < 0 || age > 6 || rain < 0 || rain > 100) return Weather.REVIEW;
            return rain >= 40 ? Weather.COVER : Weather.DRY_PLAN;
        }
    }

    enum Case {
        PICKUP(false, 0, null), RAIN(true, 0, new Forecast(2, 60)),
        STALE(true, 0, new Forecast(9, 10)), RECOVER(true, 1, new Forecast(3, 20)),
        OUTAGE(true, 2, null);
        final boolean delivery;
        final int timeouts;
        final Forecast forecast;
        Case(boolean delivery, int timeouts, Forecast forecast) {
            this.delivery = delivery;
            this.timeouts = timeouts;
            this.forecast = forecast;
        }
    }

    public record State(boolean delivery, String quote, Weather weather, int attempts) {
        boolean ready() {
            return quote != null && (!delivery || weather == Weather.COVER || weather == Weather.DRY_PLAN);
        }

        boolean canCheckWeather() {
            return delivery && quote != null && attempts < 2 && (weather == null || weather == Weather.TIMEOUT);
        }
    }

    record Report(Status status, String quote, Weather weather, List<String> trace) {}

    static Report run(Case scenario, Function<State, Action> decide) {
        var trace = new ArrayList<String>();
        String quote = null;
        Weather weather = null;
        int attempts = 0;
        Status status = Status.HANDOFF;
        for (int turn = 1; turn <= 4; turn++) {
            var state = new State(scenario.delivery, quote, weather, attempts);
            Action action;
            try {
                action = decide.apply(state);
            } catch (RuntimeException failure) {
                status = Status.UNAVAILABLE;
                trace.add("Planner unavailable: " + failure.getClass().getSimpleName());
                break;
            }
            if (action == STOP) {
                if (state.ready()) status = Status.DRAFT;
                trace.add("STOP → " + status);
                break;
            }
            if (action == QUOTE && quote == null) {
                quote = "INR 8379.00";
                trace.add("QUOTE → " + quote);
            } else if (action == FORECAST && state.canCheckWeather()) {
                weather = ++attempts <= scenario.timeouts ? Weather.TIMEOUT : scenario.forecast.advice();
                trace.add("FORECAST → " + weather);
            } else {
                trace.add("BLOCKED " + action);
                break;
            }
        }
        return new Report(status, quote, weather, List.copyOf(trace));
    }
}
