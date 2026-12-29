# Find the right deadline without an embedding index

Start with the [handbook](knowledge/index.md). Follow its links until you find both deadlines. Count how many pages you opened. Now compare your path with the program’s.

This lab reads Markdown files directly. It uses a chat model for each page and does not build or benchmark a vector index.

[Set up llama.app and LLM_MODEL](../../../README.md#run-a-lab) with a general chat model such as Qwen3.5-4B. Run from this lab folder.

```sh
./mvnw package
java -Dpages=2 -jar target/quarkus-app/quarkus-run.jar
java -jar target/quarkus-app/quarkus-run.jar
```

The first run allows two pages. If the model follows both links, the program stops just before opening `exceptions.md`. That tells you the reader ran out of pages. The answer may still be in the handbook. The second run allows three pages.

The program asks when a student can upload a pending income certificate. Here’s what a good run looks like.

```text
Reading index.md
Reading grant.md
Reading exceptions.md
If your income certificate is pending, submit the grant form and receipt by 10 August and upload the certificate by 20 August. [exceptions.md]
```

Change 20 August to 22 August in [exceptions.md](knowledge/exceptions.md). Run the last command again. Only the certificate date should change.

## Try the questions students ask next

Run each question separately. Before looking at the output, predict which page should contain the answer.

```sh
java -jar target/quarkus-app/quarkus-run.jar "My income certificate is pending. Which receipt should I attach to my Access grant form?"
java -jar target/quarkus-app/quarkus-run.jar "My bank debited my account but the college portal says unpaid. Should I pay again?"
java -jar target/quarkus-app/quarkus-run.jar "My elective is missing from my exam form. What should I send my coordinator?"
```

| Question | Expected source | What makes the answer useful? |
|---|---|---|
| Grant receipt | [exceptions.md](knowledge/exceptions.md) | It identifies the acknowledgement from the office issuing the certificate. A fee receipt serves a different purpose. |
| Missing payment | [fees.md](knowledge/fees.md) | It tells the student to wait one working day before paying again. |
| Missing elective | [subjects.md](knowledge/subjects.md) | It names both the subject code and the elective approval email. |

The reader returns one sentence at a time. Open the source to see what to do next. For example, what should you do if the payment still hasn’t appeared after a working day?

## Check a date, an unclear question and a missing rule

```sh
java -jar target/quarkus-app/quarkus-run.jar "When does exam registration close?"
java -jar target/quarkus-app/quarkus-run.jar "Which deadline applies to me?"
java -jar target/quarkus-app/quarkus-run.jar "Can I get a hostel refund?"
```

1. Check for 15 August from `exams.md`.
2. We don’t know which deadline the student means. If the model gives a date, what should it have asked first?
3. The handbook has no refund rule. The program should say it couldn’t find an answer.

## Can the reader find a new page?

**1. Write the rule once.** Save this fictional policy in `knowledge/refund.md`. If the deadline changes, this is the file to edit.

```md
---
type: Policy
title: Hostel refunds
---

# Hostel refunds

Students can request a hostel refund within seven days of payment.
```

**2. Test it before linking.** Ask the refund question again. The reader starts at the index, so it has no path to the new file yet.

**3. Add a way in.** Add the following line to [index.md](knowledge/index.md). The link describes the topic without repeating the deadline.

```md
- [Hostel refunds](refund.md) — when to request a refund
```

Run the same question again. Look for `Reading refund.md` and the seven-day rule. If the file exists but the reader misses it, check the link and its description. Use lowercase filenames and one plain sentence per line.

## What did the links save us?

We edited the files and ran the same program again. We never had to generate or refresh embeddings. The trade-off is that someone has to maintain the links. A search index covering every file could help with pages that have no incoming links.

[Reader.java](src/main/java/campus/Reader.java) reads one page at a time. [Lab.java](src/main/java/campus/Lab.java) checks the links and quotes and stops after three pages.

If the program can’t find a file, check that you’re in the lab folder. If it can’t read a reply, check the model ID and whether the model returned a valid action. Run `./mvnw test` to check the Java code without a model.
