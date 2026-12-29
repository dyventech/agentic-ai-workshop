---
theme: default
title: Agentic AI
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

<div class="kicker">04 / Agentic AI</div>
<h1 class="display">What if the<br><span class="hl">forecast fails?</span></h1>
<div class="sub">Keep a useful quote when the delivery check breaks.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

<!--
Four hours including hands-on work
0–30  Diagram the fixed sequence and the pickup counterexample.
30–85  Predict the sequence, then run the planner. Mark each action and observation.
85–115  Test the six-hour and 40 percent thresholds.
115–125  Break.
125–175  Compare the planner with the predictions. Try one instruction change.
175–215  Simulate a repeated call and a planner failure. Write a safe handoff.
215–240  Use all five scenarios to defend a policy.
-->

---

# The buyer needs two things

<div class="chat-paper"><div class="bubble">Quote the kurtis and tell me if Friday’s truck needs a cover.</div></div>

<div class="note">We have a checked ₹8,379 quote. The forecast service has stopped responding.</div>

<div v-click class="note">Which part of the reply can the shop still stand behind?</div>

<!--
The lab starts after the order was validated. All delivery inputs are simulated for a fixed Friday window in Surat.
-->

---

# Write the obvious workflow

<div class="flow mt-8"><div class="box">QUOTE</div><span class="arrow">→</span><div class="box">FORECAST</div><span class="arrow">→</span><div class="box butter">STOP</div></div>

<div class="pair"><div class="ticket"><small>Delivery</small>A forecast could affect the loading plan.</div><div class="ticket yellow"><small>Customer pickup</small>Why call the forecast service at all?</div></div>

<!--
Draw the shortest possible workflow for each. Keep the second visible for the first experiment.
-->

---

# Trace a fixed sequence on paper

<div class="lead">Try these actions for every order, including pickup.</div>

```text
QUOTE → FORECAST → STOP
```

<div v-click class="note">Where does this plan waste a call? Which case needs a second lookup?</div>

<!--
Check RECOVER too. One attempt misses the successful second observation.
-->

---

# What makes a loop useful?

<div class="workrows"><div><b>Observe</b><span>Read the quote, delivery flag, weather and attempt count.</span></div><div><b>Decide</b><span>Select a permitted action using the current state.</span></div><div><b>Act</b><span>Run a local tool and update the evidence.</span></div><div><b>Stop</b><span>Return a draft or pass unresolved work to a person.</span></div></div>

<!--
Ask which decisions are easy to encode directly. A model is only one possible policy.
-->

---

# Make the state visible

```java
record State(boolean delivery, String quote,
             Weather weather, int attempts) {}
```

<div class="pair"><div class="ticket"><small>Visible to the planner</small>The latest observations and the remaining need.</div><div class="ticket yellow"><small>Hidden from the planner</small>Which fixture is running and whether the next call will succeed.</div></div>

<!--
Open Desk.java. Look for a field that would reveal the future, then confirm it stays out of the request.
-->

---

# Inspect the model’s first decisions

From topics/agenticAI/lab with llama.app running and LLM_MODEL set

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar live
```

<div class="workrows"><div><b>PICKUP</b><span>Quote, then stop. No forecast.</span></div><div><b>RAIN</b><span>Quote, check the forecast and recommend a cover.</span></div><div><b>RECOVER</b><span>Quote, timeout, retry once and stop.</span></div></div>

<!--
Compare these targets with the observed trace. Mark each early stop or unnecessary action.
-->

---

# Is this evidence usable?

<div class="slip"><div><small>City</small>Surat</div><div><small>Window</small>Friday</div><div><small>Age</small>2 hours</div><div><small>Rain</small>60%</div><div><small>Threshold</small>40%</div><div><small>Advice</small>COVER</div></div>

<div v-click class="note">Now make the forecast nine hours old. Do you trust the rain figure?</div>

<!--
Age and rain are the two inputs in code. City and delivery window are fixed assumptions.
-->

---

# Try the edge cases

<div class="pair"><div class="ticket"><small>Six hours old, 40%</small>Within the shop’s freshness limit. COVER.</div><div class="ticket yellow"><small>Seven hours old, 39%</small>Outside the limit. REVIEW.</div></div>

<div v-click class="note">Check that an absent forecast never turns into a dry-weather recommendation.</div>

<!--
These thresholds are fictional. Change one at a time in a test. Ask what the word inclusive means here.
-->

---
layout: center
class: night
---

<div class="kicker">Decision policy</div>
<h1 class="display">Let the model<br><span class="hl">choose one step.</span></h1>

<!--
Only its next action leaves the model. Keep business rules and limits in application code.
-->

---

# Limit the menu

```java
enum Action { QUOTE, FORECAST, STOP }
record Step(Action action) {
    public Step {
        java.util.Objects.requireNonNull(action, "Missing planner action");
    }
}

@UserMessage("Current order state: {{state}}")
Step next(@V("state") Desk.State state);
```

<div class="note">The service proposes an action. There is no action for shipping goods or charging money.</div>

<!--
Open Dispatcher.java. The AI service is stateless. Java sends the state on every turn.
-->

---

# The application can say no

<div class="workrows"><div><b>Repeated quote</b><span>A quote already exists. Block the duplicate.</span></div><div><b>Early stop</b><span>Required evidence is absent. Return a handoff.</span></div><div><b>Repeated timeout</b><span>Allow at most two forecast attempts and four decisions total.</span></div></div>

<!--
Review the conditions before executing a step. Ask which limits are enforced even if the prompt changes.
-->

---

# When does a delivery draft stop?

<div class="flow mt-8"><div class="box">QUOTE</div><span class="arrow">→</span><div class="box">FORECAST</div><span class="arrow">→</span><div class="box butter">STOP</div></div>

<div class="workrows mt-6"><div><b>Fresh</b><span>COVER or DRY_PLAN → STOP → DRAFT</span></div><div><b>Timeout</b><span>First timeout → FORECAST again. Second → STOP → HANDOFF</span></div><div><b>Stale</b><span>REVIEW → STOP → HANDOFF</span></div></div>

<div class="note">A missing model action ends the run with UNAVAILABLE.</div>

<!--
These are target paths. The planner can depart from them. Ask where pickup branches off and what the application does if the planner stops too early.
-->

---

# Watch a recovery

<div class="workrows"><div><b>1 / QUOTE</b><span>Draft ₹8,379.</span></div><div><b>2 / FORECAST</b><span>The lookup times out. Preserve the quote.</span></div><div><b>3 / FORECAST</b><span>A three-hour-old forecast says 20% rain.</span></div><div><b>4 / STOP</b><span>DRAFT with DRY_PLAN.</span></div></div>

<!--
RECOVER is a deterministic fixture. Compare the observation history with the state exposed to the model after each turn.
-->

---

# When the retry also fails

<div class="flow mt-8"><div class="box">QUOTE</div><span class="arrow">→</span><div class="box">TIMEOUT</div><span class="arrow">→</span><div class="box">TIMEOUT</div><span class="arrow">→</span><div class="box butter">STOP</div></div>

<div class="pair"><div class="ticket"><small>Keep</small>The checked quotation and both failed attempts.</div><div class="ticket yellow"><small>Leave open</small>The cover decision. Assign a dispatcher to verify it.</div></div>

<div v-click class="note">Write the message you would show the shop employee.</div>

<!--
Use OUTAGE. The app retains a result in its report, with no cross-process persistence.
-->

---

# Change one planner instruction

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar live
```

<div class="workrows"><div><b>Same fixtures</b><span>The quote and weather services are still simulated.</span></div><div><b>One change</b><span>Remove the retry instruction in Dispatcher.java and rebuild.</span></div><div><b>Observe</b><span>Count unnecessary calls, early stops and handoffs.</span></div></div>

<!--
Remove the retry instruction from Dispatcher.java, rebuild and rerun. Check whether the application still bounds retries.
-->

---

# The truck leaves in 20 minutes

<div class="lead">The driver needs a cover recommendation. The buyer is waiting for the quote.</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar incident
```

<div class="workrows">
  <div><b>STALE</b><span>The forecast says 10% rain. How old was it?</span></div>
  <div><b>RECOVER</b><span>Which attempt supplied usable evidence?</span></div>
  <div><b>OUTAGE</b><span>What can you still pass to the next shift?</span></div>
</div>

<!--
If the planner stops early, use the printed trace to explain why a reading may be absent. All services are simulated.
-->

---

# Leave a note for the next shift

<div class="pair">
  <div class="ticket"><small>What we know</small>Copy the checked quote and the last observed forecast result.</div>
  <div class="ticket yellow"><small>What we still need</small>Name the missing evidence and who should get it.</div>
</div>

<div class="note moss">Could a colleague act on your note without repeating the quote or guessing the weather?</div>

<!--
Contrast a nine-hour-old reading with two timeouts. The same HANDOFF status can have different causes.
-->

---

# Try to break the loop

```java
var report = Desk.run(Case.RAIN, state -> QUOTE);
assertEquals("BLOCKED QUOTE", report.trace().getLast());
```

```sh
./mvnw test
```

<div class="note">Replace the policy with one that always stops. Can it force a draft?</div>

<!--
Inspect the planner failure test. Add a test for a premature forecast request.
-->

---

# Which policy earns its place?

<div class="workrows"><div><b>Fixed</b><span>How often did the sequence ask for unnecessary work?</span></div><div><b>Limits</b><span>Which decisions did Java block?</span></div><div><b>Model</b><span>Did it recover from a timeout? What did each extra turn cost?</span></div></div>

<div v-click class="note">Use the five traces to defend one choice for this specific shop.</div>

<!--
A deterministic rule may be the strongest solution for this small domain. Add one novel scenario before making a general claim.
-->

---
layout: cover
class: night
---

<div class="kicker">Take it back to the shop</div>
<h1 class="display">Know when<br><span class="hl">to stop.</span></h1>
<div class="sub">Show the last trusted result and the next decision a dispatcher must make.</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

---
layout: default
class: reading-page
---

<div class="kicker">04 / Agentic AI</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/agenticAI/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/agenticAI/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>Anthropic Engineering</small><a class="reading-link" href="https://www.anthropic.com/engineering/building-effective-agents" target="_blank" rel="noopener noreferrer" @click.stop>Building effective agents ↗</a></div>
  <span>Would a fixed sequence handle pickup and a forecast timeout equally well?</span>
</div>
<div class="reading-row">
  <div><small>Yao et al. · 2022</small><a class="reading-link" href="https://arxiv.org/abs/2210.03629" target="_blank" rel="noopener noreferrer" @click.stop>ReAct ↗</a></div>
  <span>Map an action and its observation to a single turn in the delivery trace.</span>
</div>
<div class="reading-row">
  <div><small>LangChain4j</small><a class="reading-link" href="https://docs.langchain4j.dev/tutorials/agents/" target="_blank" rel="noopener noreferrer" @click.stop>Agent workflows ↗</a></div>
  <span>Compare the state shared by a workflow with the State record in Desk.java.</span>
</div>
<div class="reading-row">
  <div><small>Anthropic Engineering</small><a class="reading-link" href="https://www.anthropic.com/engineering/demystifying-evals-for-ai-agents" target="_blank" rel="noopener noreferrer" @click.stop>Evaluating AI agents ↗</a></div>
  <span>How would you score a correct handoff that followed a blocked retry?</span>
</div>
