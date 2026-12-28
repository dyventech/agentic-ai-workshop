---
theme: default
title: The order is in the chat
info: Agentic AI and Applications · Prompt engineering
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

<div class="kicker">01 / Prompt engineering</div>
<h1 class="display">The order is<br><span class="hl">in the chat.</span></h1>
<div class="sub">Can the warehouse pack it?</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

<!--
Ask half the room to look away for the first screen. The other half writes a picking slip.
Swap groups for the second screen. Keep the original message hidden.
-->

---

<div class="kicker">Team A / Customer message</div>

# Write the picking slip

<div class="chat-paper">
<div class="bubble">Need 20 blue shirts, size L, by Friday please</div>
</div>

<div class="note">What should the warehouse pick? When is it due?</div>

<!--
Give Team A 30 seconds. Ask them to keep their slip to themselves.
-->

---

<div class="kicker">Team B / Extracted record</div>

# Write the picking slip

<div class="slip">
<div><small>Product</small>Shirt</div>
<div><small>Quantity</small>20 pieces</div>
<div><small>Colour</small>Blue</div>
<div><small>Deadline</small>Friday</div>
<div><small>Customer</small>Unknown</div>
<div><small>Questions</small>None</div>
</div>

<div class="note">Can you hand this to the person packing the order?</div>

<!--
The record matches the public answer key for o01. Ask both teams to read their slips aloud.
-->

---

<div class="kicker">o01 / Compare the slips</div>

# Where did size L go?

<div class="bubble">Need 20 blue shirts, <b class="hl">size L</b>, by Friday please</div>

<div class="pair">
<div class="ticket"><small>Customer</small>Already supplied the size.</div>
<div class="ticket yellow"><small>Order form</small>Has no field for size.</div>
</div>

<div v-click class="note">Keep the message with the draft. Flag the missing field for the shop team.</div>

<!--
Who should fix the problem? The customer has already answered. Keep the seven-field benchmark intact for comparison.
-->

---

# Which parts need AI?

<div class="workrows">
<div><b>Read</b><span>“bhai 3 dozen kurti maroon, Diwali pehle chahiye”</span></div>
<div v-click><b>Interpret</b><span>Recognise the product, colour and delivery request across languages.</span></div>
<div v-click><b>Calculate</b><span>3 × 12 = 36 pieces. Check the arithmetic in code.</span></div>
<div v-click><b>Confirm</b><span>A shop employee checks stock before promising a date.</span></div>
</div>

<!--
The lab asks the model to convert dozens. Ask how a production application could check it independently. Nothing in this lab places an order.
-->

---

# How a language model replies

<div class="lead">A language model generates text in small pieces called tokens. Each new token depends on the input and the tokens generated so far.</div>

<div class="flow mt-10">
<div class="box">The parcel arrives</div><span class="arrow">→</span>
<div class="box ink">model</div><span class="arrow">→</span>
<div class="box butter">tomorrow</div>
</div>
<div v-click class="note">“Tomorrow” fits the sentence. What evidence do we have that the parcel will arrive?</div>

<!--
This is an illustration. Ask for other plausible completions. Next, replace the parcel sentence with the actual order.
-->

---

# What goes into a request?

<div class="workrows">
<div><b>System</b><span>Extract the order from this message.</span></div>
<div><b>User</b><span>કાલે 30 સફેદ શર્ટ મોકલજો</span></div>
<div v-click><b>Meaning</b><span>Send 30 white shirts tomorrow.</span></div>
</div>

<div class="note">Each order starts a fresh request. Where would a previous order come from?</div>

<!--
The translation is a teaching aid. The model receives only the first two rows. Explain the difference between an instruction and customer data.
-->

---

# Seven fields, one draft

<div class="pair">
<div>
<div class="bubble">bhai 3 dozen kurti maroon, Diwali pehle chahiye</div>
<div class="note">Which values are directly stated? Which are converted?</div>
</div>
<div>

```json
{
  "customer": null,
  "item": "kurti",
  "qty": 36,
  "unit": "pieces",
  "colour": "maroon",
  "deadline": "before diwali",
  "needs_clarification": []
}
```

</div>
</div>

<!--
Expected response for o02. A missing customer name is allowed. No calendar date has been invented.
-->

---

<span class="live">LOCAL MODEL</span>

# Get the shop ready

<div class="lead">Download a chat model in llama.app and start its API. Open topics/promptEngineering/lab with JDK 21 or newer.</div>

```sh
curl -fsS http://localhost:9931/v1/models
export LLM_MODEL='your-model-id'
./mvnw package
```

<div class="note">Copy an exact model ID from the response. Keep this terminal open.</div>

<!--
On Windows use .\\mvnw.cmd for the build. The first build needs dependencies. Have the application built before the workshop.
-->

---

# A valid order can still be wrong

<div class="bubble">bhai <b>3 dozen</b> kurti maroon, Diwali pehle chahiye</div>

<div class="pair">
<div class="ticket"><small>Possible mistake / o02</small><strong class="rust">3</strong> pieces</div>
<div v-click class="ticket yellow"><small>Customer request</small><strong>36</strong> pieces</div>
</div>

<div v-click class="note">Both values are integers. The shop would ship 33 pieces too few.</div>

<!--
Explain how the answer key catches a wrong quantity. Ask which check would catch the missing size on o01.
-->

---
layout: center
class: night
---

<div class="kicker">Experiment 1 / Instructions</div>
<h1 class="display">How much can<br><span class="hl">one sentence</span> do?</h1>
<div class="sub">Keep the message and model fixed. Change the prompt.</div>

---

<span class="live">LIVE</span>

# Start with one instruction

<div class="lead">Run order o02 using the model you selected.</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar baseline o02
```

<div class="ticket mt-7"><small>prompts/baseline.txt</small>Extract the order from this message.</div>
<div class="note">Did the reply use the seven fields? Did we ask for them?</div>

<!--
Read the raw response before the verdict. Ask which output formats the instruction permits.
-->

---

# One request, two return types

<div class="lead">The same LangChain4j service can return text or a Java record.</div>

```java
@SystemMessage("{{prompt}}")
public interface OrderAssistant {
    Result<String> plain(@V("prompt") String prompt, @UserMessage String message);

    Result<Order> structured(@V("prompt") String prompt, @UserMessage String message);
}
```

<div class="note">LangChain4j maps the second response to an Order. The Result wrapper also carries token usage when available.</div>
<div class="cap">Excerpt from OrderAssistant.java. Service registration omitted.</div>

<!--
Open OrderAssistant.java. Explain @RegisterAiService and why memory is disabled between unrelated orders. Only the prompt and customer message enter the service.
-->

---

# Give the model a contract

<div class="workrows">
<div><b>Customer</b><span>Who is placing the order? “Ramesh bhai” may be the person addressed.</span></div>
<div><b>Quantity</b><span>Return an integer. Half a dozen means six.</span></div>
<div><b>Missing data</b><span>Use null for an unknown value. Keep the key.</span></div>
</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar rules o02
```

<!--
Open prompts/rules.txt. Ask a pair to improve one ambiguous line. Keep a copy of the previous prompt in the run log.
-->

---

# Teach with an example

<div class="bubble">Patel Textiles here, half dozen laal shirts kal tak</div>

<div class="flow mt-7">
<span class="chip">half dozen → 6</span>
<span class="chip">laal → red</span>
<span class="chip">kal → tomorrow</span>
</div>

<div class="note">The lab appends two solved examples to the rules. Try an order the examples never show.</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar examples o02
```

<!--
The chips are excerpts from the first example. Check for copied customer names. Run o17 to test transfer.
-->

---

# What did the return type change?

<div class="lead">Both commands use the same rules and examples. LangChain4j handles formatting for the typed response.</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar examples o02
java -jar target/quarkus-app/quarkus-run.jar structured o02
```

<div class="pair">
<div class="ticket"><small>Shape</small>Did the text parse? Did the typed call return an Order?</div>
<div class="ticket yellow"><small>Meaning</small>Did the model convert dozens correctly?</div>
</div>

<!--
Open Order.java. Compare raw text with the mapped record. A mapped value can hide formatting differences. The model may receive additional formatting instructions.
-->

---
layout: center
class: night
---

<div class="kicker">Experiment 2 / Uncertainty</div>
<h1 class="display">“Same as last time,<br><span class="hl">but red.</span>”</h1>
<div class="sub">You have no order history. What would you ask?</div>

---

# Ask for exactly what’s missing

<div class="pair">
<div>

```json
{
  "customer": null,
  "item": null,
  "qty": null,
  "unit": null,
  "colour": "red",
  "deadline": null,
  "needs_clarification": [
    "Which item and how many?"
  ]
}
```

</div>
<div class="ticket yellow"><small>o04 / Expected behaviour</small>Keep the colour. Ask for the product and quantity. Leave the unit open.</div>
</div>

<!--
The key checks that a question exists. A person should inspect whether the question is useful.
-->

---

# Which order needs a question?

<div class="workrows">
<div><b>o07</b><span>Sharma ji ka order: 15 saree green, jaldi</span></div>
<div><b>o14</b><span>laal saree 10 piece, Sunday tak, urgent hai 🙏</span></div>
<div><b>o19</b><span>Gupta Fashion — 48 white kurti, Friday</span></div>
</div>

<div v-click class="note">Only o07 needs a date. “Urgent” in o14 already comes with a deadline.</div>

<!--
Contrast an omitted deadline with an explicitly vague one. Ask participants to invent a message with no deadline.
-->

---

<span class="live">PAIR EXERCISE</span>

# Improve one question

```sh
java -jar target/quarkus-app/quarkus-run.jar structured o04
java -jar target/quarkus-app/quarkus-run.jar clarify o04
```

<div class="workrows mt-6">
<div><b>1</b><span>Read the extra instructions in prompts/clarify.txt.</span></div>
<div><b>2</b><span>Change one sentence and repeat the second command.</span></div>
<div><b>3</b><span>Try o16. The customer gave a quantity but referred to an earlier colour.</span></div>
</div>

<!--
No rebuild is needed for text files. Have pairs read their questions aloud and remove requests for known details.
-->

---

# Would the answer help the shop?

<div class="bubble">same as last order, but red</div>

<div class="pair"><div class="ticket"><small>Possible question</small>Which item?</div><div class="ticket yellow"><small>Possible question</small>Which item and how many?</div></div>

```sh
java -jar target/quarkus-app/quarkus-run.jar review o04
```

<div class="note">Both ask a question. Which reply would let you finish the draft?</div>

<!--
Compare the key with the separate USEFUL or REVISE verdict. This is a fresh call to the same model. Challenge its reason using the customer’s words.
-->

---

# What changes between runs?

<div class="lead">Temperature changes how the model samples possible next tokens. Lower values usually concentrate the choices.</div>

```sh
java -Dtemperature=0.8 -jar target/quarkus-app/quarkus-run.jar clarify o04
java -Dtemperature=0.8 -jar target/quarkus-app/quarkus-run.jar clarify o04
```

<div class="note">Compare the questions word for word. Did the meaning change?</div>
<div class="cap">Look in outputs/ for separate logs. Each live run records its prompt and settings.</div>

<!--
Equal answers on two runs cannot prove determinism. Compare timing and input tokens only where the server reports them.
-->

---

# Try all 20 orders

```sh
java -jar target/quarkus-app/quarkus-run.jar clarify all
```

<div class="workrows mt-5">
<div><b>Format</b><span>How many replies could the application read as complete records?</span></div>
<div><b>Accuracy</b><span>Which fields differed from the answer key?</span></div>
<div><b>Usefulness</b><span>Read the questions. Would the answers let the shop finish the draft?</span></div>
</div>

<!--
Time the batch before presenting. Keep model ID, temperature and elapsed time with each result.
-->

---

# The warehouse test

<div class="bubble">1 dozen black jeans, 32 size, Saturday</div>
<div class="pair">
<div class="ticket"><small>Quantity</small>12 pieces</div>
<div class="ticket yellow"><small>Size</small>32</div>
</div>
<div class="note">Try o12. What change would protect both this order and the size L shirts?</div>

<!--
Revisit the opening slip. Compare adding a size field with holding unsupported details for review. Neither change is implemented in the current contract.
-->

---
layout: cover
class: night
---

<div class="kicker">Decision / Hand the draft to the owner</div>
<h1 class="display">What would you<br><span class="hl">let it do?</span></h1>
<div class="sub">Show one useful draft, one failure and one check you would keep.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

<!--
Close with a concrete recommendation. Next time, the customer writes “Actually, make it two dozen.” What information should survive into the next turn?
-->

---
layout: default
class: reading-page
---

<div class="kicker">01 / Prompt engineering</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/promptEngineering/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/promptEngineering/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>Brown et al. · 2020</small><a class="reading-link" href="https://arxiv.org/abs/2005.14165" target="_blank" rel="noopener noreferrer" @click.stop>Few-shot learning ↗</a></div>
  <span>What changes when you add two worked orders to the prompt?</span>
</div>
<div class="reading-row">
  <div><small>LangChain4j</small><a class="reading-link" href="https://docs.langchain4j.dev/tutorials/structured-outputs/" target="_blank" rel="noopener noreferrer" @click.stop>Structured outputs ↗</a></div>
  <span>Why can a valid Order still say 3 pieces when the buyer asked for 36?</span>
</div>
<div class="reading-row">
  <div><small>Quarkus LangChain4j</small><a class="reading-link" href="https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html" target="_blank" rel="noopener noreferrer" @click.stop>AI Services ↗</a></div>
  <span>Trace the two OrderAssistant methods from prompt to return type.</span>
</div>
<div class="reading-row">
  <div><small>Promptfoo</small><a class="reading-link" href="https://www.promptfoo.dev/docs/configuration/expected-outputs/" target="_blank" rel="noopener noreferrer" @click.stop>Assertions and metrics ↗</a></div>
  <span>Design separate checks for valid JSON, correct quantities and useful questions.</span>
</div>
