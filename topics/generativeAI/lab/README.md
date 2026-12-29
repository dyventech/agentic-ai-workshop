# Conversations and context

[Study guide](../README.md) | [Slides](../slides/slides.md)

## Run the experiment

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) once. From `topics/generativeAI/lab` in the same terminal, run

```sh
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar chat
```

Inspect the conversation sent on each request. [RequestHistory.java](src/main/java/shop/RequestHistory.java) prints the first line of each customer turn and the assistant replies. Use fictional data only.

```sh
java -Dhistory=true -jar target/quarkus-app/quarkus-run.jar chat
```

| Mode | Experiment | What to look for |
|---|---|---|
| `chat` | Replay six turns with separate memory IDs. | A’s change must leave B’s draft alone. |
| `handover` | Replay a hotel order across a counter and a new phone. | The new phone has no access to the counter’s earlier turns. |
| `languages` | Send equivalent orders in three fresh chats. | Compare all four facts and the reported prompt tokens. |
| `sample` | Ask an incomplete question three times. | The reply should ask for missing details. |
| `vision` | Send the [synthetic label](label.png) and a question. | Look for KT-204, L and 24. Requires a vision model. |

```sh
java -jar target/quarkus-app/quarkus-run.jar languages
java -jar target/quarkus-app/quarkus-run.jar sample
java -Dtemperature=0.8 -jar target/quarkus-app/quarkus-run.jar sample
```

For image input, set `LLM_MODEL` to the ID of a [vision model](https://github.com/ggml-org/llama.cpp/blob/master/docs/multimodal.md). Compare the returned `Label` with the original image. A partially readable label can contain nulls. A completely empty result fails validation.

```sh
java -jar target/quarkus-app/quarkus-run.jar vision
```

## A hotel changes its order

```sh
java -Dhistory=true -jar target/quarkus-app/quarkus-run.jar handover
```

A receptionist orders 18 navy shirts for Friday. The manager changes the quantity to 24, then repeats the correction from a new phone. Here the new phone starts a fresh conversation.

1. Cover the model replies and read only the messages sent on turns 2 and 3. Which facts could you recover from each?
2. Check the first phone reply. It should keep 24 and leave the product, colour and deadline unknown.
3. Read turn 4. The manager supplies the missing details. Can you trace every field in the final draft to a message in that chat?

If the two replies look identical, inspect their histories. A lucky guess can look just like a remembered detail.

## Try a change

In [Lab.java](src/main/java/shop/Lab.java), change A’s correction to “Keep ten, make them green”. Rebuild and check that the Friday deadline survives. Compare the captured message histories in [WorkshopTest.java](src/test/java/shop/WorkshopTest.java). The test model returns known records, so inspect the live reply separately.

[Counter.java](src/main/java/shop/Counter.java) uses in-memory chats. A fresh CLI process starts over. Use fictional messages only.

[Testing and rebuilding](../../../README.md#check-a-lab)
