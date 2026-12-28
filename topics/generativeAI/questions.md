# Generative AI quiz

Choose one answer per question. Each question is worth one point.

## 1. When a language model generates a reply, what does it typically predict at each step?

- A. A list of training documents containing the full answer
- B. A new set of model weights for the current user
- C. A probability distribution over possible next tokens
- D. A confidence score for every fact in the final answer

## 2. What does the context window limit?

- A. The token budget for a request and its reply
- B. The number of users who can share a model
- C. The number of documents used to train a model
- D. The lifetime of a conversation stored by an application

## 3. What usually changes when you increase the sampling temperature while keeping the prompt and model fixed?

- A. The model can attend to more previous messages.
- B. The model receives more recent training information.
- C. The model performs more checks against the source.
- D. Less likely tokens gain a greater chance of selection.

## 4. Why can two sentences with the same meaning in different languages use different numbers of tokens?

- A. The tokenizer adds one token for every grammar rule.
- B. The tokenizer can split the texts into different units.
- C. The model assigns a token to each distinct meaning.
- D. The model counts translated words instead of input tokens.

## 5. A user asks a model to shorten its previous reply. The application sends only “Make it shorter” in a new conversation. What should the application supply?

- A. The previous reply’s token count and generation time
- B. The text to be shortened and the new instruction
- C. A higher temperature and a shorter response limit
- D. The previous conversation’s title and creation date

## 6. A model reads a scanned form. The reference number is clear, but glare covers the signature date. Which response best represents the evidence?

- A. Use the scan creation date as the signature date.
- B. Copy the nearest visible date into both fields.
- C. Complete the signature date using a similar document.
- D. Keep the number and flag the date as unreadable.

## 7. An assistant forgets an early correction during a long chat. Which first check distinguishes missing context from a model overlooking available information?

- A. Check the messages sent in the failed request.
- B. Count how many messages appear in the chat interface.
- C. Compare the model’s training date with the chat date.
- D. Check how many tokens the final reply contains.

## 8. Two users share a chat service. Which implementation keeps their histories separate across multiple turns?

- A. Use the model name as the memory ID for both users.
- B. Generate a fresh memory ID for every incoming message.
- C. Reuse one authorized conversation ID per conversation.
- D. Share one history and add the user’s name to each prompt.
