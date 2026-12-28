# Tool-assisted quotes

[Study guide](../README.md) | [Slides](../slides/slides.md)

## Run the experiment

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) once. From `topics/llmsForAgents/lab` in the same terminal, run

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar plain
```

Run the same five messages with a model that supports [function calling](https://github.com/ggml-org/llama.cpp/blob/master/docs/function-calling.md).

```sh
java -jar target/quarkus-app/quarkus-run.jar tool
```

| Mode | What runs | What counts as a match |
|---|---|---|
| `plain` | A model reads the prices and policy | The Quote record matches the key |
| `tool` | A model requests a Java calculation | One tool call, with the same Quote in the tool result, final reply and key |

Each `@P(required = false)` argument can be omitted. For “Quote some shirts”, check that the model omits the missing count and Java returns `ASK_QUANTITY`. The schema test checks the generated required list.

Inspect the arguments and tool result before judging the final record. A model can pass the wrong count to a correct calculator. Neither path sends a quotation.

## Try a change

In [Pricing.java](src/main/java/shop/Pricing.java), inspect the threshold and the quantity limit. Add a test for 1,001 pieces. Next, try 1,000 dozen. Decide whether to limit order units, pieces or both. Rebuild and check the five original cases.

[Quoter.java](src/main/java/shop/Quoter.java) uses `@ToolBox` to expose pricing only to `withTool`. [Lab.java](src/main/java/shop/Lab.java) supplies a fresh ID per transaction and prints the calls. The tests exercise tool invocation using a scripted model.

Use `./mvnw test` to check the code and `./mvnw package` to rebuild after edits. Tests use local fixtures. The experiment requires a running model.
