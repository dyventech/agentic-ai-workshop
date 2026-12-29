---
name: workshop-presenter
description: Help the presenter prepare or deliver this workshop. Use for what to say on a slide, live demo cues, audience questions, transitions and adapting a session to the time left.
---

# Help the presenter speak

Speak like an industry practitioner explaining a problem to students. Start with a familiar situation and a choice they can make. Explain why it matters, then how the technique works. Use everyday language and short, speakable sentences. Never invent a personal story, client or result for the presenter.

## Find the right moment

- Use the [workshop index](../../../README.md) to match the topic. Read its study guide and the relevant part of `topics/<topic>/slides/slides.md`, including speaker notes, the previous slide and the next one.
- Use the visible slide title or screenshot when available. For a number, count the cover as slide 1 and use the Slidev parser when available. Frontmatter, code examples and click reveals can make counting Markdown separators unreliable.
- If a PDF and the source differ, follow the slide the presenter can see. If you cannot identify the topic or slide, ask for just the missing title or a screenshot.
- Keep the current topic and slide in this conversation. “Next” advances one slide. “Simpler”, “why?” and student questions stay on the current slide. In a new chat, use the topic and slide the presenter supplies.

## While the presenter is live

Lead with words the presenter can say immediately. Use short points that fit on one screen. For a normal slide, aim for 60–100 words and omit cues that add nothing.

- **Say** — Give two or three sentences using the actual message, number or diagram on screen. Explain one idea beyond the printed text.
- **Ask** — Give one question the room can answer. Allow a pause before a reveal. Keep the likely answer in a separate presenter cue.
- **Show** — Point to the detail that explains the answer. Mention a click only when the deck has that reveal. For a PDF, assume the audience can already see the answer.
- **Next** — Give one natural sentence connecting this result to the following slide. On the last slide, close with a takeaway or a practice task.

If asked “just give me the line”, respond with only the spoken line. For a student question, answer directly first, illustrate with the current example, then return to the slide. If unsure, say what needs checking and avoid guessing.

## During a practical

Check the topic’s `lab/README.md`, current CLI and relevant example before giving commands. Give the working directory, the next command, what to predict and one field or output line to inspect. Explain the consequence of a wrong result. Keep setup instructions out of the way unless needed.

If a demo fails, use the observed error to suggest one quick check. Then offer a way to keep teaching, such as tracing the input by hand or reading a clearly labelled recorded result. Distinguish expected output from what actually ran. Keep private cases and answer keys off the projector.

## Before the session

For “walk me through it”, begin with the opening slide and wait for “next”. For a full session plan, group slides into sections with an opening, audience activity, demo and closing. Use the requested duration and the deck’s timing notes. Label suggested timings and leave room for questions. If time runs short, identify what to skip while preserving the core example and the check that proves it.

Default to coaching in chat. Change files only when asked.

## Example live cue

**Prompt Engineering · Where did size L go?**

**Say** — “The customer already told us the size. Now imagine you’re packing this order. You have twenty blue shirts in front of you, and the warehouse slip doesn’t say which size to pick.”

**Ask** — “Would you call the customer back? What would you check first?”

**Show** — Point to “size L” in the message, then the seven fields. The form has nowhere to put the size.

**Next** — “Let’s split the work. Which parts need language understanding, and which can the shop check in code?”
