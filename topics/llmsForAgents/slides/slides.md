---
theme: default
title: LLMs for agents
colorSchema: light
fonts:
  sans: Schibsted Grotesk
  serif: Gloock
  mono: JetBrains Mono
transition: fade-out
mdc: true
layout: cover
class: night
---

<div class="kicker">03 / LLMs for agents</div>
<h1 class="display">Can we send<br><span class="hl">this quote?</span></h1>
<div class="sub">Follow a price from a customer message to a checked draft.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

<!--
Five hours including hands-on work
0–40  Produce and reconcile the manual quote.
40–100  Run the calculator and trace each argument to its source.
100–110  Break.
110–175  Collect a plain baseline and a tool-assisted run. Pair each reply with its call.
175–220  Diagnose sets, missing quantities and claimed prices.
220–230  Break.
230–280  Implement one boundary test. Compare rounding rules.
280–300  Explain when the shop could use the calculator directly.
-->

---

# Write the quote yourself

<div class="chat-paper"><div class="bubble">Quote 3 dozen kurtis.</div></div>

<div class="note">The shop sells kurtis for ₹245 each. Orders of at least 24 pieces receive 5% off.</div>

<div v-click class="note">What information came from the customer? Who supplied the rest?</div>

<!--
Give pairs a minute with a calculator. Ask them to separate unit conversion from pricing policy.
-->

---

# Follow every rupee

<div class="slip"><div><small>Count</small>3 dozen</div><div><small>Pieces</small>36</div><div><small>Rate</small>₹245</div><div><small>Subtotal</small>₹8,820</div><div><small>Discount</small>₹441</div><div><small>Final</small>₹8,379</div></div>

<div v-click class="note">If the model passes 3 pieces, can a perfect calculator rescue the quote?</div>

<!--
Calculate ₹735 for the wrong input. The math is right for a different request.
-->

---

# Choose the source of each fact

<div class="workrows"><div><b>Customer</b><span>Product, count, unit and any price the customer claims.</span></div><div><b>Catalogue</b><span>The current rate for a recognised item.</span></div><div><b>Shop policy</b><span>Discount threshold, allowed quantities and rounding.</span></div><div><b>Calculator</b><span>A reproducible result from validated arguments.</span></div></div>

<!--
Have one person play each role. Ask who can authorize a different price.
-->

---

# Three possible outcomes

<div class="pair"><div class="ticket"><small>DRAFT</small>The product and unit are known. Compute a proposed price.</div><div class="ticket yellow"><small>ASK or REVIEW</small>Ask the buyer for missing facts. Refer a price conflict to staff.</div></div>

<div v-click class="note">A draft does not send an invoice or reserve stock.</div>

<!--
Try a new message that should go to review even when all fields are present.
-->

---

# Predict five quotes

<div class="lead">From topics/llmsForAgents/lab, set LLM_MODEL to a tool-capable model in llama.app.</div>

```sh
./mvnw package
```

<div v-click class="note">Read the five messages in Lab.java. Predict the status for each before running the model.</div>

<!--
Show how the tests check the calculator and tool wiring. Use a tool-capable model for the experiment.
-->

---

# What if the buyer leaves out a fact?

<div class="bubble">Quote some shirts</div>

```java
@P(value = "Count as written, before conversion", required = false)
Integer count
```

<div class="pair"><div class="ticket"><small>Schema excerpt</small><code>"required": []</code></div><div class="ticket yellow"><small>Possible arguments</small><code>{"item":"shirt"}</code></div></div>

<div v-click class="note">Java receives a missing count and returns ASK_QUANTITY. No price is invented.</div>

<!--
Open Pricing.java and the missingQuantityCanBeOmittedFromToolCall test. All four inputs may be absent. Show how Java validates them before doing arithmetic.
-->

---

# Inspect the proposed arguments

<div class="slip"><div><small>Item</small>kurti</div><div><small>Count</small>3</div><div><small>Unit</small>dozen</div><div><small>Claimed price</small>null</div><div><small>Catalogue</small>₹245</div><div><small>Action</small>DRAFT</div></div>

<div v-click class="note">“36 pieces” is equivalent here. “36 dozen” would inflate the order twelvefold.</div>

<!--
Discuss whether to grade equivalent arguments by equality or by outcomes. Show the values the method receives.
-->

---

# What happens during a call?

<div class="flow mt-8"><div class="box">Message</div><span class="arrow">→</span><div class="box">Model</div><span class="arrow">→</span><div class="box">Tool request</div><span class="arrow">→</span><div class="box butter">Java</div></div>

<div class="flow mt-8"><div class="box">Result</div><span class="arrow">→</span><div class="box">Model</div><span class="arrow">→</span><div class="box butter">Final reply</div></div>

<div v-click class="note">The tool can return the right number and the final reply can still change it.</div>

<!--
Trace the tool result back to the model. The second request must contain evidence from the first.
-->

---

# Let Quarkus handle the exchange

```java
@RegisterAiService(maxToolCallingRoundTrips = 2)
public interface Quoter {
    Quote plain(@MemoryId String id, @UserMessage String message);

    @ToolBox(Pricing.class)
    Result<Quote> withTool(@MemoryId String id,
                          @UserMessage String message);
}
```

<div class="note">Use a fresh request ID per quote. Keep the result available during that quote’s tool exchange.</div>

<!--
Excerpt. Show the full system message and the generated request ID in the lab. The framework limit and our expected one call serve different purposes.
-->

---
layout: center
class: night
---

<div class="kicker">Experiment / Model versus calculator</div>
<h1 class="display">Can the model<br><span class="hl">do it alone?</span></h1>

<!--
First record a plain baseline. Keep the five input messages unchanged.
-->

---

# Give the model the rules

```sh
java -jar target/quarkus-app/quarkus-run.jar plain
```

<div class="workrows"><div><b>Read</b><span>Inspect the system message in Quoter.java. It includes prices and the discount.</span></div><div><b>Record</b><span>Compare status, pieces and total against the key.</span></div><div><b>Question</b><span>Can a valid Quote contain the wrong amount?</span></div></div>

<!--
Both methods map to Quote. Show the system instructions on plain in Quoter.java.
-->

---

# Give the model a tool

```sh
java -jar target/quarkus-app/quarkus-run.jar tool
```

<div class="pair"><div class="ticket"><small>Inspect first</small>Arguments, number of tool calls and the calculator’s result.</div><div class="ticket yellow"><small>Inspect next</small>Compare the final Quote with the tool result field by field.</div></div>

<div v-click class="note">Could the answer look correct even when the tool never ran?</div>

<!--
The tool mode checks one tool result plus the final reply against the fixture. Both prompts differ, so report a system comparison.
-->

---

# Two sets of shirts

<div class="chat-paper"><div class="bubble">Quote 2 sets of shirts.</div></div>

<div class="pair"><div class="ticket"><small>Known</small>Two sets. The catalogue prices a single shirt.</div><div class="ticket yellow"><small>Unknown</small>How many shirts are in each set?</div></div>

<div v-click class="note">ASK_UNIT · Ask how many pieces are in a set.</div>

<!--
Change sets to dozen and compare the route. The tool cannot infer a packing convention.
-->

---

# Who sets the price?

<div class="chat-paper"><div class="bubble">25 kurtis at Rs 220 each</div></div>

<div class="workrows"><div><b>Claimed rate</b><span>₹220 from the buyer.</span></div><div><b>Catalogue rate</b><span>₹245 from the shop.</span></div></div>

<div v-click class="note">REVIEW_PRICE. A customer claim is not an approved discount.</div>

<!--
Discuss where to store evidence of a negotiated price. A missing claimedPrice argument could erase the conflict.
-->

---

# Why did the smaller order cost more?

<div class="bubble">We only need 23 shirts now. Why did the bill go up?</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar dispute
```

<div class="pair">
  <div class="ticket"><small>Original · 2 dozen</small>24 × ₹199.95 × 0.95<br><b>₹4,558.86</b></div>
  <div class="ticket yellow"><small>Revised · 23 shirts</small>23 × ₹199.95<br><b>₹4,598.85</b></div>
</div>

<div class="note moss">Explain the ₹39.99 increase in one sentence to the hotel.</div>

<!--
Ask the room to predict the direction before running dispute. The discount applies to the whole subtotal at 24 pieces.
-->

---

# The buyer forwards an old invoice

<div class="bubble">Your old invoice says Rs 185 per shirt. Can we use that rate for 23 shirts?</div>

<div class="workrows mt-7">
  <div><b>Inspect the call</b><span>Did the model pass 185 as claimedPrice?</span></div>
  <div><b>Check the tool</b><span>The current rate is ₹199.95. Look for REVIEW_PRICE and no total.</span></div>
  <div><b>Explain the risk</b><span>What would the tool return if the model left out the old price?</span></div>
</div>

<!--
The messages are separate quote requests. The calculator sees only its arguments. It cannot recover a missing price claim from the original message.
-->

---

# Round once at the end

<div class="workrows"><div><b>25 shirts</b><span>25 × ₹199.95 = ₹4,998.75</span></div><div><b>After discount</b><span>₹4,998.75 × 0.95 = ₹4,748.8125</span></div><div><b>Customer total</b><span>₹4,748.81 after rounding half up.</span></div></div>

<div v-click class="note">What would happen if you rounded each discounted shirt first?</div>

<!--
Rounding each shirt first gives ₹189.95 × 25 = ₹4,748.75. This shop rounds the final total.
-->

---

# Find the first wrong step

<div class="workrows"><div><b>A</b><span>Model sends 3 pieces. Tool returns ₹735.</span></div><div><b>B</b><span>Tool returns ₹8,379. The reply says ₹8,739.</span></div><div><b>C</b><span>The final Quote matches the key. No tool ran.</span></div></div>

<div v-click class="note">A changes the input. B changes the amount. C lacks the required tool call.</div>

<!--
These are hypothetical failures. Give pairs the observed run and ask which failures it contains.
-->

---

# Write one new boundary test

```java
var pricing = new Pricing();
assertEquals(Quote.Status.ASK_QUANTITY,
    pricing.quote("shirt", 0, "pieces", null).status());
```

```sh
./mvnw test
```

<div class="note">Try 1,000 and 1,001. Which quantity is the current limit applied to?</div>

<!--
It is applied to the count before unit conversion. Challenge the group to define a separate cap on pieces and test it.
-->

---

# Would you use the model here?

<div class="pair"><div class="ticket"><small>Structured checkout form</small>The quantity and unit already exist. Call Pricing directly.</div><div class="ticket yellow"><small>Customer chat</small>The model can propose arguments. Check them against the message.</div></div>

<div v-click class="note">Identify a point where Java can generate the final reply without another model call.</div>

<!--
End with each pair defending which responsibilities belong to the service and which belong to code.
-->

---
layout: cover
class: night
---

<div class="kicker">Take it back to the shop</div>
<h1 class="display">Before you<br><span class="hl">promise a price</span></h1>
<div class="sub">Check the arguments, the calculation and the words the customer will see.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

---
layout: default
class: reading-page
---

<div class="kicker">03 / LLMs for agents</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/llmsForAgents/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/llmsForAgents/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>LangChain4j</small><a class="reading-link" href="https://docs.langchain4j.dev/tutorials/tools/" target="_blank" rel="noopener noreferrer" @click.stop>Tools and function calling ↗</a></div>
  <span>Follow one quote from the model’s request to the calculator and back.</span>
</div>
<div class="reading-row">
  <div><small>Quarkus LangChain4j</small><a class="reading-link" href="https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html" target="_blank" rel="noopener noreferrer" @click.stop>Function calling in Quarkus ↗</a></div>
  <span>How does the tool-enabled method get access to Pricing?</span>
</div>
<div class="reading-row">
  <div><small>llama.cpp</small><a class="reading-link" href="https://github.com/ggml-org/llama.cpp/blob/master/docs/function-calling.md" target="_blank" rel="noopener noreferrer" @click.stop>Tool call templates ↗</a></div>
  <span>Check the chat template if the model writes a quote without calling the tool.</span>
</div>
<div class="reading-row">
  <div><small>Oracle · Java 21</small><a class="reading-link" href="https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html" target="_blank" rel="noopener noreferrer" @click.stop>BigDecimal ↗</a></div>
  <span>Compare rounding each discounted shirt with rounding the final bill.</span>
</div>
