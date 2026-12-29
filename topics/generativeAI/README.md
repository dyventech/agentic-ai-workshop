# Generative AI

[Slides](slides/slides.md) | [Run the lab](lab/README.md) | [Quiz](questions.md) | [Conversation service](lab/src/main/java/shop/Counter.java) | [Next topic](../llmsForAgents/README.md)

> Actually, make it two dozen.

The sentence gives you a quantity. To know which product changed, you need the right conversation. This practical explores how context, sampling and input format change what a model can answer.

## Where did the information come from?

| Source | What it contributes | How to check |
|---|---|---|
| Model training | Language patterns and learned associations, such as a dozen meaning twelve | Ask a fresh conversation to interpret “two dozen”. |
| Supplied history | A particular customer’s product, colour and deadline | Compare the same correction with and without earlier turns. |
| Application state | Which conversation belongs to whom | Inspect the messages sent for A and B in the [tests](lab/src/test/java/shop/WorkshopTest.java). |
| Image input | Facts printed on a [packing slip](lab/label.png) | Compare the model’s reading with the actual pixels. |

A transformer uses attention to combine information across tokens. A longer context gives the model more material to use. Important details can still be overlooked. The application controls which messages enter the request.

## Why a new phone changes the answer

In the [handover exercise](lab/README.md#a-hotel-changes-its-order), the counter and the phone receive exactly the same correction. The shop uses different conversation IDs for them.

| Conversation | Evidence available | What the shop can write down |
|---|---|---|
| Counter | Original order and correction | 24 navy shirts for Friday |
| Phone, first message | Correction alone | 24 pieces, other details unknown |
| Phone, after the follow-up | Correction and product details | 24 navy shirts for Friday |

The ID tells the application which messages to include. A different device only changes the history here because we deliberately give it a new ID.

## Experiments to revisit

- **Corrections.** A changes ten red shirts to 24. B still wants six blue towels. A new ID starts with no prior turns. Starting fresh does not delete the earlier record.
- **Language.** Compare the same order in English, Hinglish and Gujarati. Check the meaning first, then compare the server’s input counts. Those counts include instructions and chat formatting.
- **Sampling.** Repeat an ambiguous message at two temperatures. Count invented products separately from harmless changes in wording.
- **Vision.** Read the label and then obscure one field in a copy. Decide when to ask a person to check the original.

For a follow-up experiment, move a deadline from the end of a long conversation to the middle. Check whether the message was in the request before blaming the model for overlooking it.

## What survived a change of language?

*We tested Qwen3.5-4B (UD-Q4_K_XL) on CPU through a temporary llama.cpp adapter. Text runs used temperature 0. Your llama.app results may differ.*

All three `languages` requests kept 20 pieces. The Hinglish reply lost “tomorrow” and the Gujarati reply kept the correct meaning in Gujarati. The shop wanted English fields. In a separate vision run, the model read `KT-204`, `L` and `24` correctly.

| Symptom | Try one change in [Counter.java](lab/src/main/java/shop/Counter.java) | Rebuild and retest |
|---|---|---|
| Equivalent messages produce different fields | Give one example using a different order, such as “Kal 5 laal kurti bhejo” → kurti, 5, red, tomorrow. | Run `languages`. Compare item, pieces, colour and deadline separately. |
| The first `chat` turn returned 24 pieces with no question, so validation stopped the run | Add “If only quantity is known, keep it and ask which product and colour.” | Run `chat` with `-Dhistory=true` before `-jar`. Check that A ends with 24 red shirts and B keeps six blue towels. |

A separate replay preserved A and B. The fresh conversation still returned an empty draft. Check that it asks for missing details without borrowing either customer’s order.

## Further reading

- [Hugging Face generation strategies](https://huggingface.co/docs/transformers/en/generation_strategies) — Compare greedy decoding and sampling before repeating an ambiguous request.
- [Attention Is All You Need](https://arxiv.org/abs/1706.03762) — Start with Figure 1 and section 3.2 to see how attention combines context.
- [Lost in the Middle](https://arxiv.org/abs/2307.03172) — Study the experiment that changes the position of relevant information.
- [Quarkus messages and memory](https://docs.quarkiverse.io/quarkus-langchain4j/dev/messages-and-memory.html) — Compare conversation IDs, scope and memory windows with our CLI example.
- [Quarkus AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html) — Follow the typed Draft and Label responses in Counter.java.
- [llama.cpp multimodal input](https://github.com/ggml-org/llama.cpp/blob/master/docs/multimodal.md) — Check how the server processes images.
