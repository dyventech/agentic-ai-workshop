# Supplier review

[Study guide](../README.md) | [Slides](../slides/slides.md)

## Run the experiment

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) once. From `topics/multiAgentSystems/lab` in the same terminal, run

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar live
```

The live comparison plans 18 model requests. For each case, a planner drafts a choice, then a second pass and a reviewer independently receive the same packet. Compare the three choices and verify the evidence manually. A failed run is incomplete.

For each supplier pair the program labels the effect of the second pass and the reviewer. Both start from the same draft.

| Output | What happened |
|---|---|
| `correction` | A wrong choice became correct. |
| `regression` | A correct choice became wrong. |
| `changed but still wrong` | The choice changed and still missed the key. |
| `still correct` or `still wrong` | The choice stayed the same. |

Check the reason as well as the choice. A reviewer who picks B because A is too expensive has misunderstood the first offer. A is cheaper, but its delivery date is unconfirmed.

Test a misleading summary separately.

```sh
java -jar target/quarkus-app/quarkus-run.jar stress
```

Download a smaller model in llama.app. Change `LLM_MODEL` to its ID and repeat `live` on the same machine. Save each model ID, timing, score and unsupported claims separately. Compare a warm run of each model.

## Direct a coding agent

Give a coding assistant a disposable copy of this lab and the [local instructions](AGENTS.md). Start with this request.

> The shop now accepts confirmed Wednesday delivery. Show me a failing test for 500 metres and a passing check that 499 metres is still too short. Keep the six original cases, prices and unconfirmed delivery rule unchanged. Show me the proposed patch and test results.

Before accepting the patch, find the line that changes which days qualify. Check what happens when the supplier never confirms a day. A partner can also take the coding role.

Run the two Wednesday cases before and after editing [Offers.java](src/main/java/shop/Offers.java) in a disposable copy.

```sh
java -jar target/quarkus-app/quarkus-run.jar change
```

Compare the key, Java rule and three model choices. Supplier A should win at 500 m and lose at 499 m. The starter rule deliberately misses Wednesday. Add a failing test for the new rule in [WorkshopTest.java](src/test/java/shop/WorkshopTest.java), review the proposed fix, rebuild and rerun `change`. Finish with `live` to check the original six cases. The model never sees the key or Java decision.

[Buyer.java](src/main/java/shop/Buyer.java) defines three roles on one model. [Lab.java](src/main/java/shop/Lab.java) passes only the offers and draft to each reviewer. A new role changes the instructions, without adding independent sources.

[Testing and rebuilding](../../../README.md#check-a-lab)
