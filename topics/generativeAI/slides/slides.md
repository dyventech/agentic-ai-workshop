---
theme: default
title: Generative AI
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

<div class="kicker">02 / Generative AI</div>
<h1 class="display">Actually, make it<br><span class="hl">two dozen.</span></h1>
<div class="sub">What else should change when the customer edits an order?</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

<!--
Session A · 180 minutes
0–35  Compare the isolated correction with the previous turn. Sketch what the model receives.
35–90  Act out A and B, run chat, then compare the actual chat histories in the tests.
90–100  Break.
100–150  Swap a correction between partners. Test one reset and one long conversation.
150–180  Review a lost detail. Draw a draft that supports explicit removal.

Session B · 180 minutes
0–55  Compare the three translations. Add two matched orders and record tokens.
55–90  Repeat the sampling experiment. Separate factual changes from different phrasing.
90–100  Break.
100–150  Try the packing slip and one obscured field. Use manual inspection if vision is unavailable.
150–180  Exchange one failure and demonstrate a retest.
-->

---

# A correction arrives

<div class="chat-paper"><div class="bubble">Actually, make it two dozen.</div></div>

<div class="note">What can you safely write on the picking slip?</div>

<div v-click class="note">Quantity 24. We still need the product and any relevant options.</div>

<!--
Leave the first turn hidden. Have pairs write a response with the fewest assumptions.
-->

---

# Now read the previous turn

<div class="workrows"><div><b>Earlier</b><span>10 red shirts by Friday.</span></div><div><b>Now</b><span>Actually, make it two dozen.</span></div></div>

<div class="slip"><div><small>Quantity</small>24</div><div><small>Item</small>Shirts</div><div><small>Colour</small>Red</div><div><small>Date</small>Friday</div><div><small>Status</small>Draft</div><div><small>Change</small>Quantity</div></div>

<!--
Ask who supplied each fact. The model has no evidence of stock or payment.
-->

---

# How did “it” become shirts?

<div class="lead">A transformer can use earlier tokens to interpret a later word. Here the useful clue is in the previous message.</div>

<div class="flow mt-8"><div class="box">10 red shirts</div><span class="arrow">→</span><div class="box">“it”</div><span class="arrow">→</span><div class="box butter">24 red shirts</div></div>

<div v-click class="note">Remove the earlier message. The same completion becomes a guess.</div>

<!--
Introduce attention as a learned way to combine context. This diagram is a teaching example, not a measured attention map.
-->

---

# Training and the current request

<div class="pair"><div class="ticket"><small>Learned during training</small>A dozen usually means twelve.</div><div class="ticket yellow"><small>Supplied in context</small>This particular customer wants red shirts.</div></div>

<div v-click class="note">Editing the draft changes what the application sends next. The model weights stay fixed.</div>

<!--
Ask which fact a new conversation could recover. Contrast a stored draft with learning.
-->

---

# Two customers use one counter

<div class="workrows"><div><b>A</b><span>10 red shirts by Friday.</span></div><div><b>B</b><span>6 blue towels for Monday.</span></div><div><b>A</b><span>Actually, make it two dozen.</span></div><div><b>B</b><span>Summarise my order.</span></div></div>

<div v-click class="note">Write the two final drafts separately. Circle any fact that crossed between them.</div>

<!--
Use two colours on the board. Swap the third turn from A to B and recompute.
-->

---

# Run the conversation

<div class="lead">From topics/generativeAI/lab with llama.app running and LLM_MODEL set.</div>

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar chat
```

<div class="pair"><div class="ticket"><small>Conversation A</small>Check for 24 red shirts by Friday.</div><div class="ticket yellow"><small>Conversation B</small>Does the correction affect the six blue towels?</div></div>

<!--
Follow the local model setup in the root README. Ask for predictions before running chat.
-->

---

# One method, separate histories

```java
@ApplicationScoped
@RegisterAiService
public interface Counter {
    record Draft(String item, Integer pieces, String colour,
                 String deadline, String question) {}
    Result<Draft> reply(@MemoryId String conversation,
                         @UserMessage String message);
}
```

<div class="note">The application chooses the conversation ID. Each call uses that conversation’s history.</div>

<!--
Excerpt from Counter.java. Open the record constructor to see why a partial order requires a question. IDs are controlled by the harness. A real service must check access to every conversation.
-->

---

# Inspect the conversation history

```sh
java -Dhistory=true -jar target/quarkus-app/quarkus-run.jar chat
```

<div class="workrows"><div><b>First call</b><span>Read the correction without context.</span></div><div><b>Fourth call</b><span>Find A’s updated quantity and unchanged colour.</span></div><div><b>Fifth call</b><span>Check B still has six blue towels.</span></div></div>

<!--
The listener shows the first line of each user message and the assistant replies. It omits system instructions and image data. Check the IDs even if the replies look correct.
-->

---

# A customer switches phones

<div class="bubble">Make that 24. Keep the colour and day the same.</div>

<div class="pair">
  <div class="ticket"><small>Shop counter</small>The hotel ordered 18 navy shirts for Friday.</div>
  <div class="ticket yellow"><small>New phone</small>This correction is the first message in the chat.</div>
</div>

<div class="note moss">Which details could you fill in on each screen?</div>

<!--
A fresh memory ID starts a new history. It does not erase the original conversation. The exercise simulates a new phone by using another ID.
-->

---

# Find the first turn with enough context

```sh
java -Dhistory=true -jar target/quarkus-app/quarkus-run.jar handover
```

<div class="workrows">
  <div><b>Turns 2 and 3</b><span>Same correction, different chats. Underline what only the counter has seen.</span></div>
  <div><b>Turn 4</b><span>The customer supplies the missing details. Where did the number 24 come from?</span></div>
</div>

<div class="note moss">What would you save if another employee took over tomorrow?</div>

<!--
Inspect the actual messages sent. If a model fails to produce a valid draft, identify the turn at which the run stopped.
-->

---

# What happens in a long chat?

<div class="pair"><div class="ticket"><small>Replay earlier turns</small>Useful detail may eventually leave a limited window.</div><div class="ticket yellow"><small>Keep a current draft</small>Smaller context, but a bad update can lose a field.</div></div>

<div v-click class="note">Move the deadline to the first of 15 turns. Test whether the final reply preserves it.</div>

<!--
Pair exercise. Add fictional turns to Lab.TURNS and rebuild. Compare the actual messages passed to the model with the answer.
-->

---

# A draft is a separate record

<div class="slip"><div><small>Old count</small>10</div><div><small>Edit</small>2 dozen</div><div><small>New count</small>24</div><div><small>Product</small>Shirt</div><div><small>Deadline</small>Friday</div><div><small>Approved?</small>No</div></div>

<div class="note">Design a correction that changes colour and removes the deadline. How should the application represent “remove”?</div>

<!--
Distinguish an omitted field from an explicit removal. Draw the state change. This is a design exercise.
-->

---
layout: center
class: night
---

<div class="kicker">Second session / Model behaviour</div>
<h1 class="display">Same meaning.<br><span class="hl">Different input.</span></h1>

<!--
Start with three volunteers reading the translations.
-->

---

# Three ways to place the order

<div class="workrows"><div><b>English</b><span>Send 20 white shirts tomorrow.</span></div><div><b>Hinglish</b><span>Kal 20 safed shirt bhejo.</span></div><div><b>ગુજરાતી</b><span>કાલે 20 સફેદ શર્ટ મોકલજો.</span></div></div>

<div v-click class="note">Check quantity, colour, product and day before comparing token counts.</div>

<!--
Ask speakers to check the meaning. These translations share the same facts.
-->

---

# Count the entire request

```sh
java -jar target/quarkus-app/quarkus-run.jar languages
```

<div class="pair"><div class="ticket"><small>Held fixed</small>One model, one system instruction, a fresh ID each time.</div><div class="ticket yellow"><small>Measured</small>Reported input tokens for each complete request.</div></div>

<!--
Record unknown when usage is missing. The count includes message formatting. One triplet does not characterize an entire language.
-->

---

# Why token counts differ

<div class="lead">Tokenizers turn text into pieces. A frequent sequence can have a single token in one vocabulary and several in another.</div>

<div class="flow mt-8"><div class="box">Text</div><span class="arrow">→</span><div class="box">Tokenizer</div><span class="arrow">→</span><div class="box">Token IDs</div><span class="arrow">→</span><div class="box butter">Model</div></div>

<div v-click class="note">Use the measured counts from your run. Don’t assume which script uses more.</div>

<!--
Look at spaces, numerals and transliteration. Repeat with two more matched triplets.
-->

---

# What can vary across runs?

<div class="pair"><div class="ticket"><small>Facts to preserve</small>Two dozen means 24. The product is unknown.</div><div class="ticket yellow"><small>Wording that can vary</small>“Which item?” or “What should I make 24 of?”</div></div>

<div v-click class="note">A different sentence may still be a correct answer.</div>

<!--
Define a semantic success criterion before viewing the next outputs.
-->

---

# Change the sampling temperature

```sh
java -jar target/quarkus-app/quarkus-run.jar sample
java -Dtemperature=0.8 -jar target/quarkus-app/quarkus-run.jar sample
```

<div class="note">Lower temperatures favour the most likely next words. Each run starts three fresh chats. Count changes in wording and invented facts separately.</div>

<!--
Temperature changes how token probabilities are weighted. Three repetitions show variation but cannot prove stability.
-->

---
layout: center
class: night
---

<div class="kicker">Multimodal input</div>
<h1 class="display">The order arrives<br><span class="hl">as a photo.</span></h1>

<!--
Use the bundled synthetic label. No customer documents are required.
-->

---

# Read the packing slip

<div class="pair"><img src="/label.png" alt="Kiran Textiles packing slip with SKU KT-204, size L and 24 pieces" style="width:100%"><div class="ticket yellow"><small>Manual check</small>Write down the SKU, size and number of pieces. Which digits belong to the product code?</div></div>

<div v-click class="note">The order form in the first lab had no size field. This slip does.</div>

<!--
Compare the image with P1. Ask which letters could be confused with numbers.
-->

---

# Send pixels with the question

```java
record Label(String sku, String size, Integer pieces) {}

@UserMessage("Read the packing slip. Leave illegible values null.")
Label read(@MemoryId String conversation, @ImageUrl Image label);

```

<div class="note">Use a vision-capable model for this request. Keep the label and question fixed.</div>

<!--
Show the read method in Counter.java and the local PNG in Lab.java. Compare each mapped field with the source.
-->

---

# Run the image experiment

```sh
export LLM_MODEL='your-vision-model-id'
java -jar target/quarkus-app/quarkus-run.jar vision
```

<div class="slip"><div><small>SKU</small>KT-204</div><div><small>Size</small>L</div><div><small>Pieces</small>24</div></div>

<!--
Set the ID to a downloaded vision model. The values shown are the reference label.
-->

---

# What if a field is obscured?

<div class="pair"><div class="ticket"><small>Trial A</small>Use the supplied slip. Record all three fields.</div><div class="ticket yellow"><small>Trial B</small>Cover the size in a copy. Repeat the same question.</div></div>

<div v-click class="note">An honest “unknown” is the useful answer when the size cannot be read.</div>

<!--
Keep the original file. Replace label.png only in a disposable lab copy. If no vision model is available, perform the comparison manually.
-->

---

# Hand over one failure

<div class="workrows"><div><b>Input</b><span>Which customer turn or image exposed the problem?</span></div><div><b>Observed</b><span>Which field changed, leaked or disappeared?</span></div><div><b>Retest</b><span>Which single change would distinguish a prompt issue from missing context?</span></div></div>

<!--
Give pairs five minutes to reproduce another pair’s example. End by choosing which details should be stored in code.
-->

---
layout: cover
class: night
---

<div class="kicker">Take it back to the shop</div>
<h1 class="display">Keep the facts.<br><span class="hl">Change the draft.</span></h1>
<div class="sub">Demonstrate a correction, a reset and a case that still needs a question.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

---
layout: default
class: reading-page
---

<div class="kicker">02 / Generative AI</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/generativeAI/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/generativeAI/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>Quarkus LangChain4j</small><a class="reading-link" href="https://docs.quarkiverse.io/quarkus-langchain4j/dev/messages-and-memory.html" target="_blank" rel="noopener noreferrer" @click.stop>Messages and memory ↗</a></div>
  <span>How does a conversation ID keep two customers’ orders apart?</span>
</div>
<div class="reading-row">
  <div><small>Vaswani et al. · 2017</small><a class="reading-link" href="https://arxiv.org/abs/1706.03762" target="_blank" rel="noopener noreferrer" @click.stop>Attention Is All You Need ↗</a></div>
  <span>Use Figure 1 to locate where tokens draw on earlier context.</span>
</div>
<div class="reading-row">
  <div><small>Liu et al. · 2023</small><a class="reading-link" href="https://arxiv.org/abs/2307.03172" target="_blank" rel="noopener noreferrer" @click.stop>Lost in the Middle ↗</a></div>
  <span>Move the deadline to the middle of a long chat. Does it survive?</span>
</div>
<div class="reading-row">
  <div><small>Hugging Face</small><a class="reading-link" href="https://huggingface.co/docs/transformers/en/generation_strategies" target="_blank" rel="noopener noreferrer" @click.stop>Generation strategies ↗</a></div>
  <span>Compare greedy decoding and sampling before repeating the same order.</span>
</div>
<div class="reading-row">
  <div><small>llama.cpp</small><a class="reading-link" href="https://github.com/ggml-org/llama.cpp/blob/master/docs/multimodal.md" target="_blank" rel="noopener noreferrer" @click.stop>Multimodal input ↗</a></div>
  <span>Find the projector that lets the model read the packing slip.</span>
</div>
