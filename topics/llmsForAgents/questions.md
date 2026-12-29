# LLMs for agents quiz

Choose one answer per question. Ten questions, one point each.

## 1. In a typical tool-calling exchange, what does the model produce before the application runs a tool?

- A. A verified result from the external service
- B. An authorization decision for the current user
- C. An updated implementation of the function
- D. A function name and proposed arguments

## 2. What is the purpose of a tool’s parameter schema?

- A. To describe the function’s expected inputs
- B. To store the results of earlier function calls
- C. To decide which users have permission to call the function
- D. To prove that supplied values match the original request

## 3. Why delegate a calculation with a fixed rounding policy to a tested function?

- A. The function can infer any facts the model omitted.
- B. The function applies a repeatable, testable policy.
- C. The function automatically checks the user’s original intent.
- D. Using the function removes the need to inspect the final reply.

## 4. A tool returns a result to the model, which then writes a reply. Why inspect both outputs?

- A. The second response automatically replaces the tool’s stored data.
- B. The tool result contains the model’s next proposed action.
- C. The model may change a value while describing the tool result.
- D. The final response is guaranteed to contain every tool field.

## 5. An assistant must report the current number of available seats. Which source should it use?

- A. The seat count in a worked prompt example
- B. The model’s estimate from the venue capacity
- C. A live lookup for the requested event
- D. A booking summary from the previous month

## 6. A scheduling tool needs a date to confirm an appointment. The user supplied only a time. What should the assistant do next?

- A. Ask for the missing date before confirming.
- B. Use today’s date and mention it after booking.
- C. Reuse the date from the tool documentation.
- D. Call the tool twice with different likely dates.

## 7. A user asks to convert 2 hours to minutes. A trace shows that the model sent 2 seconds to a correctly implemented converter. Where should debugging begin?

- A. How the converter rounds fractional minutes
- B. How the final response formats decimal places
- C. How the application displays the tool name
- D. How the model chose the source unit

## 8. A Java service must verify that exactly one tool ran and the final typed answer agrees with its result. What should the method expose to its caller?

- A. The typed answer together with the model’s token count
- B. The typed answer together with the tool execution records
- C. The final text together with the list of registered tools
- D. The original input together with the available tool schemas

## 9. An assistant can check a reservation or cancel it. A feature only needs to display the current status. Which design limits what the model can do through that feature?

- A. Expose both tools and put the status tool first.
- B. Expose both tools and ask the model to avoid cancellations.
- C. Expose only the status lookup tool.
- D. Expose only the cancellation tool and ask for a preview.

## 10. A tool returns the right total, but the submitted quantity was wrong. The model copies the total exactly. Which check would reveal this error?

- A. Compare the final total with the tool result.
- B. Compare the tool arguments with the original user request.
- C. Count how many times the tool ran.
- D. Verify that the total has two decimal places.
