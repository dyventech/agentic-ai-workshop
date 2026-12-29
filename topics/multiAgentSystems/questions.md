# Multi-agent systems quiz

Choose one answer per question. Ten questions, one point each.

## 1. What does assigning different roles to two calls of the same model change directly?

- A. The training data available to each role
- B. The instructions each call receives
- C. The underlying model weights for each call
- D. The independence of the facts each role receives

## 2. What should a reviewer receive to check whether a draft is supported by its source?

- A. The source, draft and decision criteria
- B. The draft, its confidence score and generation time
- C. The draft, the author’s role and a target word count
- D. The expected answer and a request to justify it

## 3. Why might two reviewers agree on an incorrect decision?

- A. The reviewers used different prompt lengths.
- B. Each reviewer received its own conversation ID.
- C. Both may rely on the same inaccurate summary.
- D. The reviewers were called sequentially.

## 4. A draft is correct, but a reviewer replaces it with an incorrect answer. How should this change be counted?

- A. A correction made by review
- B. An unchanged successful decision
- C. A missing reviewer response
- D. A regression caused by review

## 5. You want to compare a self-check with a specialist review. Which experiment best isolates the effect of the role instructions?

- A. Give the specialist more source material and a larger model.
- B. Let the specialist see the self-check’s corrected answer first.
- C. Keep the model, settings, draft and sources identical.
- D. Use different cases for each role and compare their average latency.

## 6. Two model workflows each process ten cases. One costs ₹60 and produces three verified decisions. The other costs ₹90 and produces six. Which has the lower cost per verified decision?

- A. The first, at ₹6 per verified decision
- B. The second, at ₹15 per verified decision
- C. The second, at ₹9 per verified decision
- D. The first, at ₹12 per verified decision

## 7. A reviewer approves a claim contradicted by the original document. The reviewer saw only a summary. Which follow-up best tests whether missing evidence caused the error?

- A. Ask the planner to rewrite the draft and use a different reviewer.
- B. Run the same summary through more reviewers and count votes.
- C. Ask the reviewer to provide a longer justification from the summary.
- D. Keep the draft and instructions fixed. Supply the original source.

## 8. A coding agent proposes a change to an eligibility rule. Which check gives the strongest evidence that the patch works and preserves existing behaviour?

- A. Reproduce the failure in a test, apply the patch and rerun the full suite.
- B. Check that the project compiles and ask the coding agent to explain the change.
- C. Run the original tests and accept the patch if no files outside the rule changed.
- D. Replace the original examples with the new case and check that it passes.

## 9. A planner and a reviewer each get 8 out of 10 cases right. What can you conclude from these totals alone?

- A. The reviewer corrected exactly two mistakes.
- B. The reviewer agreed with every draft.
- C. They had equal accuracy, but may have failed on different cases.
- D. The reviewer made both of the planner’s mistakes worse.

## 10. For each input, a planner produces one draft. A self-check and a separate reviewer each receive that same draft. With no retries, how many model calls are needed for six inputs?

- A. 18
- B. 12
- C. 24
- D. 36
