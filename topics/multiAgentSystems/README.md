# Multi-agent systems

[Slides](slides/slides.md) | [Run the lab](lab/README.md) | [Quiz](questions.md) | [Buyer roles](lab/src/main/java/shop/Buyer.java) | [Workshop index](../../README.md)

> Supplier A charges ₹95 per metre with no confirmed arrival. B charges ₹101 and confirms Friday. We need 500 metres by Friday.

Choosing B costs ₹3,000 more than A’s listed price. Only B has confirmed the required date. A second agent is worth considering if it catches enough mistakes to justify the extra work.

## What the comparison measures

The planner produces a draft. A second pass and an audit role each receive that same draft and the same original offers. Both use the same configured model with separate requests. This isolates the role instructions more closely than comparing different models with different evidence.

| Compare | Question |
|---|---|
| Draft versus second pass | Does another call help? |
| Second pass versus audit | Does an explicit eligibility checklist change the result? |
| Faulty summary versus original offers | Can the reviewer correct a claim when it can see the source? |
| Model workflow versus a Java rule | Which part of this decision actually requires language interpretation? |

The program labels changes for each offer pair. Imagine a reviewer fixes the 499-metre case but then accepts an unconfirmed delivery in a different case. The number correct stays the same. The shop now faces a different risk.

Record each correction and each new mistake. Check the short evidence statement against the original offers, even if the choice matches the key. Six fictional cases are enough for a demonstration and too few to estimate a production error rate.

## When review made a decision worse

*We tested Qwen3.5-4B (UD-Q4_K_XL) on CPU through a temporary llama.cpp adapter. Text runs used temperature 0. Your llama.app results may differ.*

The draft scored **5/6**. Self-check and audit each scored **4/6**. On `short`, the draft chose B correctly. Both reviewers changed it to HOLD because A had only 499 metres, even though B could supply 500 by Friday. On `early`, all three missed the cheaper eligible offer from A.

**Try one change.** Edit only the audit instruction in [Buyer.java](lab/src/main/java/shop/Buyer.java). “Evaluate each supplier separately. Discard ineligible offers, then choose the cheapest remaining offer. Use HOLD only when none remain.”

**Retest** with `live` after rebuilding. Keep the six inputs, model and temperature fixed. Count wrong drafts corrected and correct drafts overturned. Check the supporting facts on `short` and `early` before deciding whether the six extra audit calls helped.

## Closing exercise — change the software

The [offer rule](lab/src/main/java/shop/Offers.java) recognises Thursday and Friday. Wednesday now counts too. In a disposable copy, use the [lab instructions](lab/AGENTS.md) and ask a coding agent or a partner to inspect the rule and propose a failing test. Preserve the existing six cases. Use the two Wednesday offers in `change` to compare Java and the model before and after the edit. Review the diff and run the tests before accepting the change.

## Closing exercise — trial a small language model

Use the [lab comparison commands](lab/README.md) to repeat the same experiment with two model sizes. Record hardware, model tag, cold start, repeated run time, supported choices and minutes spent correcting the results. Time the same work manually. Divide total trial cost, including staff time, by supported decisions. If none are supported, report that the trial failed. If another person fixes every output, include that time in the recommendation.

| Run | Supported decisions / 6 | Incomplete cases | Review time | Total time |
|---|---|---|---|---|
| Manual | | | | |
| Smaller model | | | | |
| Larger model | | | | |

## Further reading

- [Self-Refine](https://arxiv.org/abs/2303.17651) — Compare iterative feedback with our single reconsideration pass.
- [How we built a multi-agent research system](https://www.anthropic.com/engineering/multi-agent-research-system) — Study delegation, coordination and cost in a larger application.
- [Why Do Multi-Agent LLM Systems Fail?](https://arxiv.org/abs/2503.13657) — Use the failure categories to analyse one disagreement between reviewers.
- [AGENTS.md](https://agents.md/) — See how to give a coding assistant repository-specific build and test instructions.
- [Phi-3 technical report](https://arxiv.org/abs/2404.14219) — Read how a small model was evaluated and compare its benchmarks with the shop’s task.
- [llama.app models](https://llama.app/models) — Choose two sizes from the same model family for the local comparison.
