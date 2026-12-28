# Prompt engineering

Turn an English, Hinglish or Gujarati message into an order a shop can review. You’ll compare prompt changes on the same 20 fictional orders.

> Need 20 blue shirts, size L, by Friday please

Keep the original message beside the extracted order. Can the warehouse fill the order from the seven fields alone?

## Run the experiment

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) once. From `topics/promptEngineering/lab` in the same terminal, run

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar baseline o02
```

## Experiments

Use the same command with a different mode. The second argument is an order ID or `all`. Temperature defaults to 0. Set it with the Java system property shown below. Prompt files are read on every run. Rebuild only after Java or configuration changes.

| Mode | Change | Inspect |
|---|---|---|
| `baseline` | One [instruction](prompts/baseline.txt) | Does the response use the expected keys? |
| `rules` | Specify [fields and conversions](prompts/rules.txt) | Does three dozen become 36 pieces? |
| `examples` | Append two [examples](prompts/examples.txt) | Does the rule transfer to a new message? |
| `structured` | Use the same prompt file and return an [Order](src/main/java/shop/Order.java) through LangChain4j | Did the shape improve? Are the values correct? |
| `clarify` | Keep the typed response and append [ambiguity rules](prompts/clarify.txt) | Which details does the model ask for? |
| `review` | Run `clarify` and ask the same model in a fresh call to assess the questions | Does its reason match the original message? |

```sh
java -jar target/quarkus-app/quarkus-run.jar rules o02
java -jar target/quarkus-app/quarkus-run.jar examples o02
java -jar target/quarkus-app/quarkus-run.jar structured o02
java -jar target/quarkus-app/quarkus-run.jar structured o04
java -jar target/quarkus-app/quarkus-run.jar clarify o04
java -jar target/quarkus-app/quarkus-run.jar review o04
java -jar target/quarkus-app/quarkus-run.jar clarify all
```

Try rewriting one rule. Repeat on o11 (Gujarati) and o17 (half a dozen). To inspect variability, repeat this command twice with the same prompt.

```sh
java -Dtemperature=0.8 -jar target/quarkus-app/quarkus-run.jar clarify o04
```

## How structured output works

The [AI Service](src/main/java/shop/OrderAssistant.java) declares two return types. LangChain4j returns text for `plain` and maps the response to a Java record for `structured`. The `Result` wrapper keeps token usage when available.

```java
Result<String> plain(@V("prompt") String prompt, @UserMessage String message);
Result<Order> structured(@V("prompt") String prompt, @UserMessage String message);
```

The two runs use the same workshop instructions. LangChain4j can add formatting instructions or use provider capabilities for typed output. The model never receives the answer key.

## Check the result

| Field | Rule | Examples |
|---|---|---|
| `customer` | Business or person **placing** the order, exactly as written. `null` if not stated. The person being *addressed* ("Ramesh bhai, …") is not the customer. | `"Mehta Garments"`, `null` |
| `item` | Lowercase, singular, English. Fabrics use the fabric name. | `"shirt"`, `"kurti"`, `"saree"`, `"cotton"` |
| `qty` | Integer. **1 dozen = 12**, half dozen = 6. `null` if not stated ("some", "same as before"). | `36` |
| `unit` | `"pieces"`, `"metres"` or `"sets"`. `null` if `qty` is `null`. | `"pieces"` |
| `colour` | Lowercase English. Translate: laal → red, kala → black, safed → white. `null` if not stated or only "same as before". | `"red"`, `"navy blue"` |
| `deadline` | One of: `today`, `tomorrow`, `day after tomorrow`, a weekday (`monday`…`sunday`), `next week`, `before diwali`. Translate: aaj → today, kal → tomorrow, parso → day after tomorrow. Vague ("jaldi", "urgent" alone) → `null`. Not mentioned → `null`. | `"friday"` |
| `needs_clarification` | List of questions to ask the customer. **Non-empty** if `item`, `qty` or `colour` is unknown, or the deadline is vague. Empty `[]` otherwise. | `["Which colour is 'wahi wala'?"]` |

Plain runs check the entire text as JSON, including field names and types. Structured runs check the mapped Java record. Mapping may hide formatting differences or coerce a value, so a successful mapping alone cannot prove the original text was valid JSON. Both paths check the unit and reject questions without letters. A match also requires exact field values against the [answer key](data/answers.jsonl). For questions the key checks only whether the list should be empty. In `review`, each valid order gets a separate USEFUL or REVISE verdict and a reason. Check the reason yourself. The second call receives the message and draft. Its verdict stays separate from the field score. Timing and token counts cover extraction only.

Each run writes a new file under `outputs/`. Successful live runs record the prompt, model, temperature, duration, any available token counts and either `raw` text or a `mapped` order. Compare runs on the same [orders](data/orders.jsonl). A failed model call stops the batch and leaves any earlier results in the log.

## Code

- [OrderAssistant.java](src/main/java/shop/OrderAssistant.java) defines the two methods and disables chat memory between orders.
- [Check.java](src/main/java/shop/Check.java) checks the response and identifies differing fields.
- [Lab.java](src/main/java/shop/Lab.java) runs the selected cases and records the results.

Use `./mvnw test` to check the code and `./mvnw package` to rebuild after edits. Tests use local fixtures. The experiment requires a running model.
