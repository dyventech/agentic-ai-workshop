package shop;

import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import static shop.Desk.*;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject Dispatcher dispatcher;

    @Override public int run(String... args) {
        String mode = args.length == 0 ? "live" : args[0];
        if (args.length > 1 || !java.util.Set.of("live", "incident").contains(mode)) {
            System.err.println("Use live or incident.");
            return 2;
        }
        var cases = mode.equals("incident") ? new Case[]{Case.STALE, Case.RECOVER, Case.OUTAGE} : Case.values();
        for (Case scenario : cases) {
            var report = Desk.run(scenario, state -> dispatcher.next(state).action());
            System.out.println("\n" + scenario + " | " + report.status() + " | quote " + report.quote());
            report.trace().forEach(step -> System.out.println("  " + step));
            if (report.weather() != null && report.weather() != Weather.TIMEOUT) {
                System.out.printf("  Reading was %d hours old, rain chance %d%%%n",
                        scenario.forecast.age(), scenario.forecast.rain());
            }
            if (report.status() == Status.UNAVAILABLE) {
                System.err.println("Planner unavailable. Check llama.app, LLM_MODEL and the mapped response.");
                return 1;
            }
        }
        return 0;
    }
}
