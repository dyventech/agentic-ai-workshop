# Agentic AI

[Slides](slides/slides.md) | [Run the lab](lab/README.md) | [Quiz](questions.md) | [Decision loop](lab/src/main/java/shop/Desk.java) | [Next topic](../multiAgentSystems/README.md)

> Quote the kurtis and check whether Friday’s truck needs a cover.

A checked quote can survive a weather outage. The question is how much the application should do before it stops and hands the rest to a person.

## When the driver calls

The [warehouse exercise](lab/README.md#the-truck-leaves-in-20-minutes) asks you to explain two handoffs. Both can leave the buyer with the same ₹8,379 quote.

- A **stale forecast** arrived, but it was nine hours old. The shop accepts readings up to six hours old.
- During an **outage**, neither attempt returned a forecast. Retrying again would exceed the shop’s limit.

A useful handover names the missing evidence. “Quote checked. Need a current forecast before advising the driver” gives the next shift a place to start.

## Read a decision trace

| Observation | Permitted next step | Reason |
|---|---|---|
| No quote yet | QUOTE | The order was validated earlier. |
| Quote present, pickup | STOP | No delivery advice is needed. |
| Quote present, delivery requested | FORECAST | The dispatcher needs evidence for the cover decision. |
| First timeout | FORECAST again or hand off | One retry remains. |
| Stale forecast or second timeout | STOP and hand off | The evidence is insufficient. |

The [dispatcher](lab/src/main/java/shop/Dispatcher.java) proposes one of three actions. Java checks whether that action is allowed and records the result. The trace shows observable decisions and evidence. It is enough to reconstruct a failure without access to a model’s private reasoning.

## Compare three policies

Sketch a fixed sequence that requests a forecast even for pickup. Compare it with the model’s trace. Each turn sends the current State to the dispatcher. Java enforces the action limits and checks whether the draft is complete.

Try a policy that always asks for another quote. Explain the difference between a blocked duplicate, an unavailable planner and a forecast that returned unusable data. Then design a handoff containing the verified quote, last observation and unresolved question.

## Why did every order need a handoff?

*We tested Qwen3.5-4B (UD-Q4_K_XL) on CPU through a temporary llama.cpp adapter. Text runs used temperature 0. Your llama.app results may differ.*

All five runs ended in HANDOFF. Only STALE and OUTAGE needed one. PICKUP requested a second quote. RAIN and RECOVER requested another forecast after receiving usable advice. Java blocked those actions. STALE also reached the right outcome through a blocked call.

**Try one change.** In [Dispatcher.java](lab/src/main/java/shop/Dispatcher.java), put the stopping conditions first. “If a quote exists, STOP for pickup, COVER, DRY_PLAN, REVIEW or two timeouts. Retry only the first TIMEOUT.” Keep the Java limits in place.

**Retest** with `live` after rebuilding. Aim for three drafts, two handoffs and zero blocked calls. Inspect RECOVER for one retry and OUTAGE for a retained quote after two timeouts. Count both outcomes and unnecessary calls.

## Further reading

- [Building effective agents](https://www.anthropic.com/engineering/building-effective-agents) — Compare workflows with model-directed action selection and decide where a rule is enough.
- [ReAct](https://arxiv.org/abs/2210.03629) — Read the examples of actions followed by observations. Map those observations to the fields of State.
- [LangChain4j agents](https://docs.langchain4j.dev/tutorials/agents/) — Compare framework orchestration with the small explicit loop in this lab.
- [Demystifying evals for AI agents](https://www.anthropic.com/engineering/demystifying-evals-for-ai-agents) — Look for the distinction between a run’s trajectory and its eventual outcome.
