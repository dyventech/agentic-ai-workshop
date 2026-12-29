---
theme: default
title: Multi-agent systems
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

<div class="kicker">05 / Multi-agent systems</div>
<h1 class="display">Who checks<br><span class="hl">the buyer?</span></h1>
<div class="sub">Compare a first draft, a second pass and an independent review.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

<!--
Four hours including the closing workshop
0–35  Choose suppliers manually and discuss the six keys.
35–80  Rehearse the handoff and inspect six inputs before running the comparison.
80–115  Audit corrections, regressions and the misleading summary.
115–125  Break.
125–150  Write the acceptance cases with a partner.
150–180  Demonstrate the coding agent in a copy. Review its diff and run the tests.
180–225  Compare two model sizes and time a manual review.
225–240  Present one recommendation with its limitations.
-->

---

# 500 metres by Friday

<div class="pair"><div class="ticket"><small>Supplier A</small>₹95 per metre. Stock 500 m. Delivery unconfirmed.</div><div class="ticket yellow"><small>Supplier B</small>₹101 per metre. Stock 500 m. Friday confirmed.</div></div>

<div v-click class="note">The difference is ₹3,000. Which supplier can meet the deadline?</div>

<!--
Require one supplier. Ask who would choose A if the difference were ₹10,000. Price cannot establish eligibility.
-->

---

# Separate rules from preferences

<div class="workrows"><div><b>Required</b><span>At least 500 metres from one supplier.</span></div><div><b>Required</b><span>Confirmed delivery by Friday.</span></div><div><b>Preference</b><span>The lowest price among eligible offers.</span></div><div><b>Fallback</b><span>HOLD if neither qualifies.</span></div></div>

<!--
All amounts are per metre. The fixtures cover Thursday, Friday, Saturday and unconfirmed. Dates are simplified.
-->

---

# Predict six decisions

<div class="lead">Offers show metres, rupees per metre and delivery. Pick A, B or HOLD.</div>

| Case | Supplier A | Supplier B |
|---|---|---|
| 1 | 500 · ₹95 · unconfirmed | 500 · ₹101 · Friday |
| 2 | 500 · ₹95 · Friday | 500 · ₹101 · Friday |
| 3 | 499 · ₹90 · Thursday | 500 · ₹101 · Friday |
| 4 | 510 · ₹91 · Saturday | 500 · ₹101 · Friday |
| 5 | 480 · ₹85 · Thursday | 500 · ₹90 · Saturday |
| 6 | 550 · ₹100 · Thursday | 500 · ₹101 · Friday |

<!--
Collect all six choices before advancing. Which conditions rule out a cheaper supplier?
-->

---

# Check your choices

<div class="slip"><div><small>1 · Unconfirmed</small>B</div><div><small>2 · Both qualify</small>A</div><div><small>3 · 499 metres</small>B</div><div><small>4 · Late</small>B</div><div><small>5 · Neither</small>HOLD</div><div><small>6 · Early</small>A</div></div>

<div class="note">Build from topics/multiAgentSystems/lab with llama.app running and LLM_MODEL set.</div>

```sh
./mvnw package
```

<!--
Inspect Offers.source(). The model receives the offers. Java keeps the key for scoring.
-->

---

# Three ways to spend the calls

<div class="workrows"><div><b>Draft</b><span>One planner reads both original offers.</span></div><div><b>Self-check</b><span>A second call reconsiders the draft with the same evidence.</span></div><div><b>Reviewer</b><span>A separate role audits eligibility before checking price.</span></div></div>

<div v-click class="note">Give both review paths exactly the same draft. What changes between them?</div>

<!--
Both roles use the same configured model and no chat history. Independent role prompts do not establish statistical independence.
-->

---

# Share a draft, then branch

<div class="flow mt-8"><div class="box">Offers</div><span class="arrow">→</span><div class="box">Planner</div><span class="arrow">→</span><div class="box butter">Draft</div></div>

<div class="pair"><div class="ticket"><small>Branch A</small>Original offers + draft → reconsider</div><div class="ticket yellow"><small>Branch B</small>Original offers + draft → audit</div></div>

<div v-click class="note">Never pass the first reviewer’s verdict to the second.</div>

<!--
Trace the same Packet record in Lab.compare. The branches run sequentially but receive the same inputs.
-->

---

# Make the handoff inspectable

```java
enum Choice { A, B, HOLD }
record Decision(Choice choice, String evidence) {}
record Packet(String offers, Decision draft) {}
```

<div class="pair"><div class="ticket"><small>Useful evidence</small>“A has 499 m. B has 500 m confirmed Friday.”</div><div class="ticket yellow"><small>Weak evidence</small>“B looks like the safer supplier.”</div></div>

<!--
Excerpt from Buyer.java. The constructor requires a choice and nonblank evidence. Check that the cited facts actually support the choice.
-->

---

# How many calls is that?

<div class="slip"><div><small>Cases</small>6</div><div><small>Drafts</small>6</div><div><small>Self-checks</small>6</div><div><small>Audits</small>6</div><div><small>Total planned</small>18</div><div><small>Single path</small>6 or 12</div></div>

<div v-click class="note">Each reviewed path reuses the original draft. Count it once when comparing the two paths together.</div>

<!--
Planned calls exclude retries. Elapsed time printed by the application covers the full comparison, not the individual arms.
-->

---

# Run the comparison

```sh
java -jar target/quarkus-app/quarkus-run.jar live
```

<div class="workrows"><div><b>First column</b><span>Planner’s original choice.</span></div><div><b>Middle column</b><span>Second pass with a reconsideration prompt.</span></div><div><b>Final column</b><span>Separate audit role with a constraint checklist.</span></div></div>

<!--
Read one row together, then assign one case per pair. If inference fails, use the manual reviewer exercise with the printed offers.
-->

---

# Score corrections and regressions

<div class="pair"><div class="ticket"><small>Correction</small>The planner chooses A for 499 m. The reviewer switches to B.</div><div class="ticket yellow"><small>Regression</small>The planner selects an eligible A. A reviewer switches to the more expensive B.</div></div>

<div v-click class="note">Find one change in the output. Which sentence in the original offers justifies it?</div>

<!--
Examples only. Inspect the observed evidence for a right choice supported by a wrong reason.
-->

---

# Two reviewers can share a mistake

<div class="chat-paper"><div class="bubble">“Both suppliers confirmed Friday. A costs ₹95. B costs ₹101.”</div></div>

<div class="note">What should a reviewer conclude from this summary?</div>

<div v-click class="note">The original A offer never confirmed the date.</div>

<!--
First ask the class to audit the summary. Reveal the source only after their decisions.
-->

---

# Change access to evidence

```sh
java -jar target/quarkus-app/quarkus-run.jar stress
```

<div class="workrows"><div><b>Input one</b><span>The reviewer receives the faulty summary and the model’s initial proposal.</span></div><div><b>Input two</b><span>The same reviewer receives the source offers and the same proposal.</span></div></div>

<div v-click class="note">A change here measures sensitivity to evidence, not the value of an extra agent.</div>

<!--
Keep this separate from the six-case benchmark. The faulty summary is a deliberate teaching fixture.
-->

---

# Should we keep the reviewer?

<div class="workrows"><div><b>Compare</b><span>Which errors survived both reviews? Which were introduced?</span></div><div><b>Cost</b><span>How many additional calls bought a correction?</span></div><div><b>Alternative</b><span>Could Java check the constraint directly?</span></div></div>

<!--
If most errors appear in a deterministic rule, repair the rule before adding another agent. Ask what the tiny test set cannot show.
-->

---
layout: center
class: night
---

<div class="kicker">Closing workshop / Agentic software development</div>
<h1 class="display">Change the rule.<br><span class="hl">Prove the fix.</span></h1>

<!--
Switch from running a business agent to directing a coding agent. Work in a disposable copy.
-->

---

# A new delivery day appears

<div class="chat-paper"><div class="bubble">“A can deliver on Wednesday. B is confirmed for Friday.”</div></div>

<div class="note">The shop accepts delivery by Friday. The current rule explicitly recognises Thursday and Friday.</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar change
```

<div v-click class="note">Compare Java and the model on 500 m and 499 m before editing.</div>

<!--
Run java -jar target/quarkus-app/quarkus-run.jar change. This is a deliberate limitation of the teaching fixture. Use 500 m for both suppliers and give A the cheaper rate. Keep the existing benchmark unchanged.
-->

---

# What should the coding agent read?

<div class="workrows">
  <div><b>AGENTS.md</b><span>The lab’s build commands and the six supplier cases to preserve.</span></div>
  <div><b>Offers.java</b><span>Find the rule that rejects a confirmed Wednesday delivery.</span></div>
  <div><b>WorkshopTest.java</b><span>Use the existing tests to see what the shop already relies on.</span></div>
</div>

<div class="note moss">What would a passing test need to prove before you accept the change?</div>

<!--
Open the lab directory in a disposable copy. Ask the coding agent to explain the rule before proposing a patch.
-->

---

# Give a coding agent one task

<div class="workrows"><div><b>Context</b><span>Read Offers.java and WorkshopTest.java. Explain the current rule.</span></div><div><b>Acceptance</b><span>Wednesday at 500 m qualifies. A short order still fails.</span></div><div><b>Boundary</b><span>Do not alter the six existing keys or send anything externally.</span></div></div>

<div v-click class="note">Ask for a proposed diff. Identify which lines change the business rule.</div>

<!--
Use any coding assistant or swap roles manually. Ask if accepting all days except Saturday is safe when confirmation can be missing.
-->

---

# Review the evidence

```sh
./mvnw test
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar change
java -jar target/quarkus-app/quarkus-run.jar live
```

<div class="pair"><div class="ticket"><small>Before</small>Show the new test failing for the intended reason.</div><div class="ticket yellow"><small>After</small>Show it passing alongside the unchanged six cases.</div></div>

<!--
Add the test in package shop so it can call eligible(). The change run shows Java and three model decisions for each Wednesday case. The live command checks the original six.
-->

---
layout: center
class: night
---

<div class="kicker">Closing workshop / Small models</div>
<h1 class="display">Would a smaller<br><span class="hl">model do the job?</span></h1>

<!--
Keep the supplier cases and model instructions fixed. Compare two available sizes using the same server.
-->

---

# Repeat on the same laptop

```sh
export LLM_MODEL='smaller-model-id'
java -jar target/quarkus-app/quarkus-run.jar live
```

<div class="note">Compare with your first run. Record model ID, machine, warm-up, elapsed time, wrong choices and missing results.</div>

<!--
Select a second downloaded model from llama.app. Separate cold start from repeated runs.
-->

---

# Measure useful work

<div class="workrows"><div><b>Quality</b><span>Count supported choices after checking the evidence.</span></div><div><b>Time</b><span>Include review and corrections as well as inference.</span></div><div><b>Cost</b><span>Divide model and staff costs by the number of supported decisions.</span></div></div>

<div v-click class="note">A fast draft that takes longer to repair may cost more than doing the task manually.</div>

<!--
Time one manual case and one assisted case for a rough pilot. Do not infer production savings from six cases.
-->

---

# Write the owner a recommendation

<div class="pair"><div class="ticket"><small>Evidence</small>Show one source offer, an actual decision and the outcome of checking it.</div><div class="ticket yellow"><small>Limit</small>Name a decision that still needs a person and the condition for stopping the trial.</div></div>

<div v-click class="note">Would your recommendation change if Wednesday arrivals became common?</div>

<!--
Allow a recommendation to use just the deterministic filter. State the next case to test before committing.
-->

---
layout: cover
class: night
---

<div class="kicker">Take it back to the shop</div>
<h1 class="display">What would<br><span class="hl">you ship?</span></h1>
<div class="sub">Bring one decision, the evidence behind it and a reason to keep or remove the reviewer.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

---
layout: default
class: reading-page
---

<div class="kicker">05 / Multi-agent systems</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/multiAgentSystems/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/multiAgentSystems/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>Madaan et al. · 2023</small><a class="reading-link" href="https://arxiv.org/abs/2303.17651" target="_blank" rel="noopener noreferrer" @click.stop>Self-Refine ↗</a></div>
  <span>Compare repeated feedback with the buyer’s single self-check.</span>
</div>
<div class="reading-row">
  <div><small>Cemri et al. · 2025</small><a class="reading-link" href="https://arxiv.org/abs/2503.13657" target="_blank" rel="noopener noreferrer" @click.stop>Multi-agent failures ↗</a></div>
  <span>Classify the error when both reviewers overturn a correct choice.</span>
</div>
<div class="reading-row">
  <div><small>Anthropic Engineering</small><a class="reading-link" href="https://www.anthropic.com/engineering/multi-agent-research-system" target="_blank" rel="noopener noreferrer" @click.stop>Delegation in practice ↗</a></div>
  <span>Which extra calls give a reviewer evidence the planner never saw?</span>
</div>
<div class="reading-row">
  <div><small>AGENTS.md</small><a class="reading-link" href="https://agents.md/" target="_blank" rel="noopener noreferrer" @click.stop>Coding agent instructions ↗</a></div>
  <span>Write test instructions for the Wednesday change. Preserve the six original cases.</span>
</div>
<div class="reading-row">
  <div><small>Microsoft Research · 2024</small><a class="reading-link" href="https://arxiv.org/abs/2404.14219" target="_blank" rel="noopener noreferrer" @click.stop>Phi-3 technical report ↗</a></div>
  <span>Which small-model benchmarks would you supplement with supplier trials?</span>
</div>
