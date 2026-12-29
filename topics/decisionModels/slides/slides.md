---
theme: default
title: Who can help this student?
info: Agentic AI and Applications · Decision models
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

<div class="kicker">07 / Decision models</div>
<h1 class="display">Who can help<br>this student?</h1>
<div class="sub">Decision models</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

---

<div class="kicker">A message to the college office</div>

# Where would you send this?

<div class="bubble">My scholarship is delayed and I cannot pay my exam fees.</div>

<div class="flow mt-10"><div class="box">A · Examinations</div><div class="box">B · Scholarships</div><div class="box">C · Placements</div></div>

<div class="note">Do they want to know when the money will arrive, or do they need more time to pay?</div>

<!--
Take a vote. Ask who would call the student first.
-->

---

<div class="kicker">Decision models</div>

# What are we asking the model to do?

<div class="workrows">
  <div><b>1 · Student</b><span>Describes a delayed scholarship and an exam fee problem.</span></div>
  <div><b>2 · Model</b><span>Scores each of the three offices as a possible match.</span></div>
  <div><b>3 · Help desk</b><span>Uses the scores to decide whether to forward the message or ask a question.</span></div>
</div>

<div class="note moss">Who sets the cutoff for forwarding a message?</div>

<!--
Point out that the desk can still ask a question even though clarification is absent from the three model choices.
-->

---

<div class="kicker">What we send to the model</div>

# Give each team a letter

```text
[State]
My scholarship is delayed and I cannot pay my exam fees.

[Question]
Which team should handle this request?

[Options]
A. Examinations
B. Scholarships
C. Placements

Answer:
```

<!--
Show the full prompt in Lab.java. The state is simply what we know so far.
-->

---

<div class="kicker">What we get back</div>

# How close was the second choice?

<div class="lead">In both examples, B comes first. Look at the gap between B and A.</div>

<div class="score-example">
  <b>First message</b>
  <div class="score-strip"><span style="width:5%"></span><strong style="width:90%">B · 90%</strong><span style="width:5%"></span></div>
  <span>A 5% · B 90% · C 5% &nbsp; | &nbsp; B leads by 85 percentage points</span>
  <b>Second message</b>
  <div class="score-strip"><span style="width:48%">A · 48%</span><strong style="width:50%">B · 50%</strong><span style="width:2%"></span></div>
  <span>A 48% · B 50% · C 2% &nbsp; | &nbsp; B leads by 2 percentage points</span>
</div>

<div class="note moss">Which message would you check before forwarding?</div>

---

<div class="kicker">Reading the scores</div>

# Ask for one token

<div class="lead">A token is a piece of text. Here, each letter and its leading space form one token.</div>

<div class="flow"><div class="box mono">“ A”</div><div class="box mono">“ B”</div><div class="box mono">“ C”</div></div>

1. Ask for the **20 most likely tokens** at the first position.
2. Look for **all three letters**, including their spaces.
3. If a letter is missing, mark the message **unscored**. Its probability is unknown.

<!--
Show logprobs and topLogprobs in Lab.request. A missing token may still have some probability.
-->

---

<div class="kicker">An example calculation</div>

# What does 75% mean here?

<div class="flow"><div class="box">A · 10%</div><div class="box butter">B · 60%</div><div class="box">C · 10%</div><div class="box ghost">Other tokens · 20%</div></div>

<div class="pair">
  <div class="ticket"><small>1 · Add the three letters</small>10% + 60% + 10% = <b>80%</b></div>
  <div class="ticket yellow"><small>2 · Find B’s share</small>60 ÷ 80 = <b>75%</b></div>
</div>

<div class="note moss">How would you check how often B is actually correct?</div>

<!--
Decision.java uses Math.exp to convert each log probability. The sum for A, B and C is called option mass.
-->

---

<div class="kicker">Two checks before forwarding</div>

# Can a 90% share be misleading?

<div class="lead">Imagine we get these probabilities for the next token.</div>

<div class="flow"><div class="box">A · 1%</div><div class="box butter">B · 18%</div><div class="box">C · 1%</div><div class="box ghost">Other tokens · 80%</div></div>

- **B’s share** — 18 ÷ 20 = 90% among the three letters.
- **All three letters** — Together they account for just 20%.
- **Our rule** — Below 50% in total, ask for clarification.

<!--
The 50% cutoff is a teaching choice. Ask what might happen if a chat model starts with a sentence.
-->

---

<div class="kicker">Our scholarship example / Recorded on CPU</div>

# Should we forward it?

<div class="flow"><div class="box">Examinations 21.6%</div><div class="box butter">Scholarships 74.7%</div><div class="box">Placements 3.6%</div></div>

- **Total for A, B and C** — 91.9% clears the 50% minimum.
- **Scholarships** — 74.7% falls short of the 80% cutoff.

<div class="bubble agent mt-6">Do you need a scholarship update, more time to pay the exam fees, or both?</div>

<!--
Rounded results from direct llama.cpp inference with the Jev-style Q8_0 model. The reply is an example of what a person could ask.
-->

---

<div class="kicker">Try it / decisionModels/lab</div>

# Same scores, two cutoffs

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar 0.80 0.70
```

<div class="lead mt-6">Find s4. The program asks the model once and applies both rules to its reply.</div>

<div class="pair">
  <div class="ticket"><small>80% cutoff</small>At 74.7%, ask for clarification.</div>
  <div class="ticket yellow"><small>70% cutoff</small>At 74.7%, suggest Scholarships.</div>
</div>

<div class="note moss">Which change would save this student time?</div>

<!--
Set LLM_MODEL to the decision model. The program only prints the proposed action.
-->

---

<div class="kicker">Message s6</div>

# “I’ve lost my hostel key.”

<div class="pair">
  <div class="ticket"><small>Recorded CPU result</small>Placements came first with 36.2%.</div>
  <div class="ticket yellow"><small>Missing option</small>None of the three offices handles hostel keys.</div>
</div>

<div class="note moss">Would a 95% score make Placements the right office?</div>

<div class="cap">Try another message that none of the teams can handle. Predict the outcome first.</div>

---

<div class="kicker">Review the six messages</div>

# Which mistakes did it make?

<div class="lead">Compare the two cutoffs. Mark each case where the action changed.</div>

<div class="workrows">
  <div><b>Wrong team</b><span>How often would the student end up at the wrong office?</span></div>
  <div><b>Extra question</b><span>How often did the program ask for details it already had?</span></div>
  <div><b>Missing scores</b><span>How many messages couldn’t we score at all?</span></div>
</div>

<div class="note moss">Which mistake would cost the student the most time?</div>

<!--
Use s4 to discuss the cost of a wrong transfer. A general chat model is an optional check for token compatibility.
-->

---
layout: default
class: reading-page
---

<div class="kicker">07 / Decision models</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/decisionModels/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/decisionModels/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>Hugging Face</small><a class="reading-link" href="https://huggingface.co/chaoliangUNSW/Jev-Style-Qwen3.5-2B-Decision-GGUF" target="_blank" rel="noopener noreferrer" @click.stop>Jev-style model card ↗</a></div>
  <span>Check the prompt layout and label tokens.</span>
</div>
<div class="reading-row">
  <div><small>llama.cpp</small><a class="reading-link" href="https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md" target="_blank" rel="noopener noreferrer" @click.stop>Server reference ↗</a></div>
  <span>Inspect the chat completion options.</span>
</div>
<div class="reading-row">
  <div><small>OpenAI Cookbook</small><a class="reading-link" href="https://developers.openai.com/cookbook/examples/using_logprobs" target="_blank" rel="noopener noreferrer" @click.stop>Using logprobs ↗</a></div>
  <span>Read alternative tokens at one position.</span>
</div>
<div class="reading-row">
  <div><small>Guo et al.</small><a class="reading-link" href="https://proceedings.mlr.press/v70/guo17a.html" target="_blank" rel="noopener noreferrer" @click.stop>Calibration ↗</a></div>
  <span>Compare predicted confidence with observed accuracy.</span>
</div>
