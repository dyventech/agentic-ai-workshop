# Decision models quiz

Choose one answer per question. Ten questions, one point each.

## 1. Why give each team a letter?

- A. To hide the question
- B. To make all teams equally likely
- C. To give the model a short way to choose a team
- D. To tell the model which team is correct

## 2. What does the score for the next token tell us?

- A. How likely the model is to produce that token next
- B. How long the student will wait
- C. How often the team has solved this problem
- D. How many students asked the same question

## 3. Two answers start with the same token. Why is that a problem here?

- A. The model will ignore the question
- B. Both answers must be correct
- C. The model cannot read the options
- D. The first token alone cannot tell the two answers apart

## 4. Which Java operation converts a natural log probability back to a probability?

- A. Math.abs
- B. Math.exp
- C. Math.round
- D. Math.sqrt

## 5. A gets 10%, B gets 60% and C gets 10%. What share does B get among these three?

- A. 60%
- B. 70%
- C. 75%
- D. 80%

## 6. C is missing from the top 20 tokens. What should the lab do?

- A. Report that it could not score this message
- B. Give C a score of zero
- C. Choose A automatically
- D. Split the remaining score equally

## 7. Why add up the probabilities for A, B and C before comparing them?

- A. To decide how long the prompt should be
- B. To count the teams
- C. To check how fast the server is
- D. To see whether the model mostly favours other tokens

## 8. The top team gets 75% and the three letters together pass the 50% check. What changes when we lower the cutoff from 80% to 70%?

- A. The model chooses another letter
- B. The program now suggests forwarding the message
- C. The leading score goes up
- D. The program asks for more information both times

## 9. How can you check what happens when the right team is missing?

- A. Ask about something none of the teams handles
- B. Ask the easiest question twice
- C. Use only questions about one team
- D. List the teams in alphabetical order

## 10. How would you check whether an 80% score is reliable?

- A. Check that the reply is valid JSON
- B. Count how many letters the model returned
- C. Check how often the top team was right across many labelled examples near 80%
- D. Look at the highest score on one message
