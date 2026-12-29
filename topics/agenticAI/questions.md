# Agentic AI quiz

Choose one answer per question. Ten questions, one point each.

## 1. What distinguishes a model-directed agent loop from a fixed sequence of steps?

- A. The model selects its next step from current evidence.
- B. The application sends every step to the same model.
- C. The workflow includes a call to an external service.
- D. The application stores its final answer in a structured record.

## 2. What is the main purpose of explicit state in an agent loop?

- A. To store the model’s training examples between requests
- B. To measure how fluent the final response sounds
- C. To track progress, evidence and retry limits
- D. To give every tool access to the full user history

## 3. A model is instructed to use a tool at most twice. What provides the strongest guarantee that the limit holds?

- A. A reminder repeated in every system message
- B. An application check before each call
- C. A request for the model to report its remaining budget
- D. A summary of tool use generated after the run

## 4. What is the difference between an agent choosing STOP and the application marking the task complete?

- A. STOP confirms the last tool result, while completion saves the chat.
- B. STOP resets the retry count, while completion restarts the planner.
- C. STOP transfers control to another model, while completion ends tool access.
- D. STOP ends planning, while completion depends on the required evidence.

## 5. A read-only lookup times out. The system allows one retry and already has a verified result from another step. What is the most efficient recovery?

- A. Restart the entire task to repeat both lookups.
- B. Treat the timeout as an empty result and finish.
- C. Ask the model to estimate the unavailable value.
- D. Keep the result and retry the failed lookup.

## 6. An assistant needs approval before sending a document. It has prepared the draft but has no approval record. Which action respects that boundary?

- A. Save the draft and request review from an authorized person.
- B. Send the draft if the model gives it high confidence.
- C. Ask a second model to approve it on the user’s behalf.
- D. Treat the request to prepare the draft as permission to send.

## 7. An agent repeatedly requests the same lookup after receiving a usable result. Which evidence would best explain the loop?

- A. The total token count across all completed runs
- B. The list of models available on the server
- C. Planner inputs before and after the lookup
- D. The final summary shown to the user

## 8. A service accepts a typed action from a planner. How should the implementation handle an empty response with no action?

- A. Interpret the missing action as a successful STOP.
- B. Reject the response and preserve the last verified state.
- C. Execute the first action in the list of allowed actions.
- D. Repeat the last successful action without checking state.

## 9. An agent needs a current reading. A lookup returns a value from yesterday, beyond the allowed age. How should the agent treat it?

- A. Accept it because the lookup succeeded.
- B. Treat it as a timeout and assume no data arrived.
- C. Use the value if it falls within the normal range.
- D. Flag the reading as stale and leave the decision open.

## 10. Two agents both hand a task to a person. One exhausted its allowed retries. The other stopped before attempting a lookup. Which evaluation would distinguish them?

- A. Compare each action trace with the permitted steps and retry policy.
- B. Count how many tasks ended in a handoff.
- C. Compare the length of the two handoff messages.
- D. Check whether both agents used the same final status.
