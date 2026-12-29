# Decision models

[Slides](slides/slides.md) · [Lab](lab/README.md) · [Quiz](questions.md)

> My scholarship is delayed and I cannot pay my exam fees.

Who should get this message? The scholarship office can check the payment. The exam office can help with the deadline. Before sending the student to either office, you might ask what they need.

## What does the model do?

A decision model scores the choices we give it. For this exercise, we want to know which office should read a message first. The student’s message is the **state**, meaning the information available when we make the decision.

We give it the message and three choices. A means Examinations, B means Scholarships and C means Placements. We ask how likely each letter is to come next.

The lab uses a community model called Jev-style Qwen3.5-2B. Here’s what we got when we ran the Q8_0 file directly with llama.cpp on a CPU.

| Team | Share among the three choices |
|---|---:|
| Examinations | 21.6% |
| Scholarships | 74.7% |
| Placements | 3.6% |

We rounded the numbers. Scholarships came first. Is that enough to forward the message?

## What does the program do?

We picked 80% as a starting point. Since 74.7% is below that, the program prints `CLARIFY`. Someone at the desk could ask, “Do you need a payment update, more time to pay your exam fees, or both?”

Run the [two cutoffs together](lab/README.md#compare-two-cutoffs-on-the-same-messages). At 70% the exact same scores send the message to Scholarships. The code only prints the suggestion. It never contacts a team.

## Where do the percentages come from?

The model can produce other text too. Imagine A gets 10%, B gets 60% and C gets 10%. Together that’s 80%. B accounts for 60 out of those 80, or 75% of the three choices.

In the code, `Math.exp` converts each log probability back to a probability. We call the sum for A, B and C their **mass**. If it’s below 50%, we ask for clarification even if one letter leads by a lot. This check assumes the server gives us the original probabilities before filtering.

## Why check the total first?

Suppose the model often starts its reply with “I think…”. The first token might be the word “I” instead of one of our letters. Here’s how that could affect the result.

| Example | A | B | C | Total for the letters | B’s share of that total | What the desk does |
|---|---:|---:|---:|---:|---:|---|
| Most of the probability goes to letters | 4% | 72% | 4% | 80% | 90% | Suggest Scholarships |
| Most goes to other tokens | 1% | 18% | 1% | 20% | 90% | Ask for clarification |

B has the same share in both examples. In the second row, the three letters together account for only one fifth of the probability. That’s why we check their total before we use B’s share.

There’s another case you might see in the lab. If the API leaves C out of the top 20 tokens, we don’t know its probability. We mark the message **unscored**. That’s different from `CLARIFY`, where we had all three scores and decided to ask a question.

## Try it

Think of a request that none of the three teams can handle. Write down what you’d do, then add it to the lab. If the model gives a team 95%, would you still follow its suggestion?

## Further reading

- [Jev-style model card](https://huggingface.co/chaoliangUNSW/Jev-Style-Qwen3.5-2B-Decision-GGUF) — Check the prompt layout and label tokens.

- [Server reference](https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md) — Inspect the chat completion options.

- [Using logprobs](https://developers.openai.com/cookbook/examples/using_logprobs) — Read alternative tokens at one position.

- [Calibration](https://proceedings.mlr.press/v70/guo17a.html) — Compare predicted confidence with observed accuracy.
