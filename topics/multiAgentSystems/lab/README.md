# Supplier review

[Study guide](../README.md) | [Slides](../slides/slides.md)

## Run the experiment

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) once. From `topics/multiAgentSystems/lab` in the same terminal, run

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar live
```

The live comparison plans 18 model requests. For each case, a planner drafts a choice, then a second pass and a reviewer independently receive the same packet. Compare the three choices and verify the evidence manually. A failed run is incomplete.

Test a misleading summary separately.

```sh
java -jar target/quarkus-app/quarkus-run.jar stress
```

Download a smaller model in llama.app. Change `LLM_MODEL` to its ID and repeat `live` on the same machine. Save each model ID, timing, score and unsupported claims separately. Compare a warm run of each model.

## Try a change

Run the two Wednesday cases before and after editing [Offers.java](src/main/java/shop/Offers.java) in a disposable copy.

```sh
java -jar target/quarkus-app/quarkus-run.jar change
```

Compare the key, Java rule and three model choices. Supplier A should win at 500 m and lose at 499 m. The starter rule deliberately misses Wednesday. Add a failing test for the new rule in [WorkshopTest.java](src/test/java/shop/WorkshopTest.java), review the proposed fix, rebuild and rerun `change`. Finish with `live` to check the original six cases. The model never sees the key or Java decision.

[Buyer.java](src/main/java/shop/Buyer.java) defines three roles on one model. [Lab.java](src/main/java/shop/Lab.java) passes only the offers and draft to each reviewer. A new role changes the instructions, without adding independent sources.

Use `./mvnw test` to check the code and `./mvnw package` to rebuild after edits. Tests use local fixtures. The experiment requires a running model.
