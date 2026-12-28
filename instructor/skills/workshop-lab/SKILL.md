---
name: workshop-lab
description: Author a workshop practical, starter files, fictional cases and evaluation checks for the presenter.
---

# Build a practical

Read the README and AGENTS.md in `topics/<topic>/lab/` when present. Identify the behaviour participants will demonstrate and an observable failure before changing code. Use the practical list for exercise IDs and the delivery plan for module ownership.

- Keep a practical runnable independently in `topics/<topic>/lab/`. Include the objective, minimum setup, one quick run, expected output shape and one change participants can test. Preserve the stack for existing labs. Check the workshop requirements before choosing one for a new topic.
- Give the presenter a small fictional case set with a normal request, an ambiguity and a failure. Put private examples and reference solutions under `instructor/pNN/`. Keep the public sample runnable and the evaluation criteria visible.
- For model comparisons, vary one factor, keep case IDs fixed and save each run separately. Distinguish response format, field correctness and business usefulness. Count missing responses and record model/settings with measured results.
- Exercise deterministic checks without a model first. Use a temporary workspace for generated outputs. Check the documented quick run when its dependencies are available. For a bug fix, verify the original failing case and an unaffected case.
- Confirm that the deck, starter and evaluation agree on field names, input paths and success criteria. Update the topic study guide and lab README when commands, examples or references change.

- Use llama.app for inference. Prefer typed Quarkus LangChain4j AI Services and Java records. Keep model doubles in tests. Java owns state, limits, calculations and evaluation. Use raw text only when comparing response formats.
