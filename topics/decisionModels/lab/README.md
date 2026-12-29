# Which office should get this message?

[Set up llama.app](../../../README.md#run-a-lab) for this lab. If you already have the decision model, skip the download.

```sh
llama download -hf chaoliangUNSW/Jev-Style-Qwen3.5-2B-Decision-GGUF:Q8_0
curl -fsS http://localhost:9931/v1/models
```

From this lab folder, use the decision model’s `id` in the first line.

```sh
export LLM_MODEL='your-decision-model-id'
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

Find message s4. Here’s an example based on a direct CPU run with the Q8_0 model.

```text
s4 My scholarship is delayed and I cannot pay my exam fees.
EXAMINATIONS 21.6% SCHOLARSHIPS 74.7% PLACEMENTS 3.6% mass 0.919 (expected CLARIFY)
  0.8 -> CLARIFY
```

The three letters got 91.9% of the total probability. Scholarships got 74.7% of that. The program asks for clarification because the leading team got less than 80%.

## Compare two cutoffs on the same messages

```sh
java -jar target/quarkus-app/quarkus-run.jar 0.80 0.70
```

The program asks the model once per message. It then uses the same scores twice. Any change in the suggested action comes from the cutoff.

- **s1** — A clear scholarship request. Did either cutoff cause an unnecessary question?
- **s4** — A delayed scholarship and an exam fee problem. Did lowering the cutoff send the student to an office before we knew what they needed?
- **s6** — A missing hostel key. Which office is missing from our list?

For the desk, count incorrect transfers and extra questions separately. Count missing scores as a third category. Decide which mistake costs the student more time.

## Optional check with a general chat model

```sh
LLM_MODEL='your-general-chat-model-id' java -jar target/quarkus-app/quarkus-run.jar 0.80
```

Check whether all three label tokens appear. A chat model might start a sentence instead of choosing a letter. Record that separately from a wrong transfer.

## Where to look if scores are missing

[Lab.java](src/main/java/campus/Lab.java) asks LangChain4j for the top 20 possible first tokens. [Decision.java](src/main/java/campus/Decision.java) looks for ` A`, ` B` and ` C`. The leading spaces matter.

Keep the decision model’s original chat template. If the model starts with an explanation or uses different tokens, a letter may be missing. We leave that message unscored because we don’t know the missing probability.

If every call fails, check the API and model ID. The server needs to support `logprobs` and `top_logprobs`. Run `./mvnw test` to check the maths without a model.
