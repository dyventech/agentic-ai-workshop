# LLMs for agents

[Slides](slides/slides.md) | [Run the lab](lab/README.md) | [Quiz](questions.md) | [Calculator](lab/src/main/java/shop/Pricing.java) | [Next topic](../agenticAI/README.md)

> Quote 3 dozen kurtis.

The model interprets a message. The application looks up the rate, checks the unit and applies a discount. The final record can still disagree with the calculation.

## Follow one quote

| Step | Result | Authority |
|---|---|---|
| Interpret | kurti, 3, dozen | Buyer’s message |
| Convert | 36 pieces | Unit rule |
| Look up | ₹245 per piece | Shop catalogue |
| Apply discount | ₹8,820 × 0.95 | Fictional policy for at least 24 pieces |
| Return | ₹8,379.00 | Calculator result |

A tool is a function the model can request. The [service](lab/src/main/java/shop/Quoter.java) registers the pricing method, and LangChain4j manages the exchange. The tool sees the proposed arguments. It cannot detect a price conflict if the model silently drops the buyer’s claimed price.

## How can one fewer shirt cost more?

In the [hotel invoice exercise](lab/README.md#investigate-a-disputed-bill), removing one shirt saves ₹199.95 but loses a ₹239.94 discount on the original order. The bill goes up by ₹39.99.

The hotel then asks for a rate from an old invoice. The model needs to pass that amount to the tool. The shop decides whether to honour it. Look at the arguments before blaming the arithmetic.

## Diagnose the first mistake

1. Compare the original message with the tool arguments. Did “three dozen” become “three pieces”?
2. Check the calculation separately. Test the boundary at 23 and 24 pieces and round the final amount once.
3. Compare the final Quote record with the single tool result. Check status, pieces and total.
4. Decide whether the model needs a second turn. A fixed quote template could display the tool result directly.

Try changing the count to 1,001, then try 1,000 dozen. The sample caps the incoming count before conversion. Decide whether the business actually needs a cap on pieces.

## Where did the quote go wrong?

*We tested Qwen3.5-4B (UD-Q4_K_XL) on CPU through a temporary llama.cpp adapter. Text runs used temperature 0. Your llama.app results may differ.*

The model matched **1/5** quotes in `plain` and **2/5** in `tool`. The calculator correctly priced three dozen kurtis at ₹8,379. The other failures started in the arguments the model supplied.

| Message | Observed | Expected |
|---|---|---|
| 25 kurtis at Rs 220 each | Missing unit led to ASK_UNIT | REVIEW_PRICE |
| Quote some shirts | Invented a count of 1 | ASK_QUANTITY |
| Quote 25 shirts | Missing unit led to ASK_UNIT | DRAFT for ₹4,748.81 |

**Try one change at a time.** In [Quoter.java](lab/src/main/java/shop/Quoter.java), tell `withTool` to use `pieces` for a number followed by individual garments. Then try a separate instruction to omit the count for “some”.

**Retest** all five messages in `tool` after each rebuild. Inspect the arguments first. Make sure “two sets” still needs clarification and three dozen still means 36 pieces.

## Further reading

- [LangChain4j tools](https://docs.langchain4j.dev/tutorials/tools/) — Follow a complete function call from the request to the result seen by the model.
- [Quarkus function calling](https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html) — Find declarative tool registration and argument descriptions.
- [llama.cpp function calling](https://github.com/ggml-org/llama.cpp/blob/master/docs/function-calling.md) — Check the model and template used for tool calls.
- [Java BigDecimal](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html) — Review decimal construction, scale and rounding before changing the pricing policy.
