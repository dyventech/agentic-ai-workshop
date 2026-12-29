# Prompt engineering quiz

Choose one answer per question. Ten questions, one point each.

## 1. What makes an instruction a few-shot prompt?

- A. It requests several answers to the same question.
- B. It shows example inputs and desired outputs.
- C. It splits one instruction into several steps.
- D. It asks the model to explain its answer.

## 2. What is the main purpose of specifying an output schema in a prompt?

- A. To verify each claim against the source document
- B. To determine which examples the model remembers
- C. To set the priority of competing instructions
- D. To define expected fields and their types

## 3. An assistant receives task instructions and a document to analyse. Why label the two sections separately?

- A. To distinguish instructions from source text
- B. To prevent the document from using context tokens
- C. To make the document available in future conversations
- D. To give instructions found in the document higher priority

## 4. Which test gives the best evidence that adding examples improved a prompt on unfamiliar inputs?

- A. Score the new prompt on the examples it now contains.
- B. Compare the new prompt on short inputs with the old prompt on long ones.
- C. Compare both prompts on the same unseen cases with the same model settings.
- D. Run the new prompt on a larger model and compare the scores.

## 5. A meeting transcript says “We should release soon.” The extractor needs a calendar date. Which instruction best preserves the evidence?

- A. Use the date of the meeting as the release date.
- B. Infer the date from the nearest example in the prompt.
- C. Use the next working day and mark the date as confirmed.
- D. Return a missing date and ask for a specific day.

## 6. An assistant must tag requests as billing, access or other. It often confuses “charged twice” with “cannot sign in to pay”. Which prompt edit most directly targets that confusion?

- A. Ask for a confidence score alongside each label.
- B. Show how the two cases differ with labelled examples.
- C. Repeat the three category names at the end of the prompt.
- D. Ask for the result as a single uppercase word.

## 7. A response passes JSON validation but lists a deadline one week later than the source specifies. What would catch this error?

- A. Check whether the date field is present.
- B. Check whether the response can be parsed a second time.
- C. Compare the date with the source.
- D. Check whether the date uses the required format.

## 8. You want to compare free-text and typed extraction in a Java AI service. Which implementation makes the comparison most useful?

- A. Keep inputs and instructions fixed. Vary the return type.
- B. Use free text for simple cases and a record for difficult cases.
- C. Add worked examples only to the method returning a record.
- D. Use different models for the two return types.

## 9. A prompt returns valid records for 20 messages. Fifteen records match every expected value. What is the exact-match rate?

- A. 25%
- B. 75%
- C. 85%
- D. 100%

## 10. A user writes “Translate this into French by Friday” but provides no text. Which follow-up asks only for the missing information?

- A. Which language should I use?
- B. When do you need it?
- C. What language and deadline do you prefer?
- D. Which text should I translate?
