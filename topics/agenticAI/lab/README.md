# Delivery decisions

[Study guide](../README.md) | [Slides](../slides/slides.md)

## Run the experiment

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) once. From `topics/agenticAI/lab` in the same terminal, run

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar live
```

| Scenario | Target behaviour |
|---|---|
| PICKUP | Skip weather and keep the quote |
| RAIN | 60% probability, advise a cover |
| STALE | A nine-hour-old forecast requires review |
| RECOVER | First timeout, second lookup succeeds |
| OUTAGE | Two timeouts, retain the quote and hand off |

In `live`, only the next action comes from the model. External services stay simulated. A planner failure, including a missing action, produces UNAVAILABLE and stops the run. Drafts are terminal output only.

## The truck leaves in 20 minutes

The Surat warehouse has a checked quote for 36 kurtis. The driver needs to know whether to cover the cartons. Read the last three scenarios as alternative versions of the same afternoon.

```sh
java -jar target/quarkus-app/quarkus-run.jar incident
```

- **STALE** — A 10% rain forecast looks reassuring. Find the age of the reading before you trust it.
- **RECOVER** — Count the attempts. Which result lets the driver use the dry-weather plan?
- **OUTAGE** — Check whether the ₹8,379 quote survived both timeouts.

Write a two-line note for the next shift. State what you verified and what someone still needs to check. Use only the events printed in your run. If the planner stopped early, say which observation never arrived.

## Try a change

Add a [test](src/test/java/shop/WorkshopTest.java) for a policy that requests FORECAST before a quote. Verify that the application blocks it. Next, change the freshness rule from six hours to four in [Desk.java](src/main/java/shop/Desk.java). Retest both sides of the new boundary.

Compare the [planner instructions](src/main/java/shop/Dispatcher.java) with the Java checks. Which limits would survive an incorrect instruction?

[Testing and rebuilding](../../../README.md#check-a-lab)
