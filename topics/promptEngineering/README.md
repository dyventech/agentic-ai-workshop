# Prompt engineering

[Slides](slides/slides.md) | [Run the lab](lab/README.md) | [Quiz](questions.md) | [Prompt files](lab/prompts/) | [Next topic](../generativeAI/README.md)

How do you know an AI system understood an order? Start by asking what someone will do with its answer.

> Need 20 blue shirts, size L, by Friday please

The seven-field order can match the answer key perfectly and still lose the size. The customer supplied it. The form gave it nowhere to go.

## How to check an answer

| Question | Example failure | What to change |
|---|---|---|
| Can the application read it? | Extra prose around the JSON | Request a typed response and check mapping failures. |
| Is the value correct? | Three dozen becomes three pieces | Add a conversion example and check a new quantity. |
| Can the warehouse act on it? | The draft loses size L | Keep the message with the draft and revise the form or flag the detail. |

The [AI service](lab/src/main/java/shop/OrderAssistant.java) exposes a plain response and a typed [Order](lab/src/main/java/shop/Order.java). A successful mapping only tells you what the application received. Inspect the original input before deciding whether the answer is useful.

## Try it later

1. Run `baseline o02` from the lab guide. Check whether the model preserved the unit and converted three dozen to 36 pieces.
2. Compare `examples o02` with `structured o02`. Keep the prompt files unchanged. Identify what the return type changes.
3. Compare `clarify o04` and `clarify o16`. A useful question should ask for only the missing information.
4. Design a test for “32 blue shirts” and “12 black jeans, size 32”. Decide where to store size without confusing it with count.

## When a match still needs work

*We tested Qwen3.5-4B (UD-Q4_K_XL) on CPU through a temporary llama.cpp adapter. Text runs used temperature 0. Your llama.app results may differ.*

`structured o02` correctly converted three dozen to 36 pieces. On `review o04`, “same as last order, but red” matched the key even though the model asked four questions. The key checks whether a question exists. The reviewer said REVISE, then incorrectly assumed access to previous orders.

**Try one change.** Add this example to [clarify.txt](lab/prompts/clarify.txt). “For ‘same as before, but blue’, keep blue and ask ‘Which item and how many?’ Leave an omitted deadline alone.”

**Retest** with `review o04` and `review o16`. For o04, look for red and a question covering product and quantity. For o16, check that the model keeps 24 shirts and asks only about colour. Judge the reviewer’s reason against the original message.

## Further reading

- [Promptfoo assertions and metrics](https://www.promptfoo.dev/docs/configuration/expected-outputs/) — Separate checks for JSON structure and field values from judgements about the questions.
- [Language Models are Few-Shot Learners](https://arxiv.org/abs/2005.14165) — Read the zero-shot and few-shot definitions, then identify which runs supply examples.
- [LangChain4j structured outputs](https://docs.langchain4j.dev/tutorials/structured-outputs/) — Compare formatting instructions with provider-supported JSON Schema.
- [Quarkus AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html) — Trace how a Java interface becomes a model call and what the result wrapper exposes.
- [llama.app](https://llama.app/) — Download and run the local model used in the labs.
