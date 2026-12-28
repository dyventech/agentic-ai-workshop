package shop;

import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import static shop.Desk.*;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject Dispatcher dispatcher;

    @Override public int run(String... args) {
        if (args.length > 1 || (args.length == 1 && !"live".equals(args[0]))) {
            System.err.println("Use live.");
            return 2;
        }
        for (Case scenario : Case.values()) {
            var report = Desk.run(scenario, state -> dispatcher.next(state).action());
            System.out.println(scenario + " " + report);
            if (report.status() == Status.UNAVAILABLE) {
                System.err.println("Planner unavailable. Check llama.app, LLM_MODEL and the mapped response.");
                return 1;
            }
        }
        return 0;
    }
}
