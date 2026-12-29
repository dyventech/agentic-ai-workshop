# Open Knowledge Format

[Slides](slides/slides.md) · [Lab](lab/README.md) · [Quiz](questions.md)

**Do we need embeddings to answer questions about a college handbook?** For this example, the handbook already tells us where to look.

- **Open Knowledge Format (OKF)** describes how to organise the handbook in readable files with headings, fields and links.
- **Embeddings** help us search by meaning. We can build a search index from those same files if finding the right page becomes difficult.

## A student has two receipts

It’s 9 August. Asha has paid her college fees and applied for an income certificate. She has a receipt for each. Her certificate won’t be ready until the 14th.

> The grant form closes tomorrow. Can I still apply? Which receipt should I upload?

## Find the answer

Open the [college handbook](lab/knowledge/index.md). The [grant page](lab/knowledge/grant.md) says applications close on 10 August. If you stop there, you might tell the student they’re too late.

Follow the link to [document exceptions](lab/knowledge/exceptions.md). Now you can give a useful reply.

> Yes. Submit the form by 10 August with the acknowledgement you got when you applied for the income certificate. You can upload the certificate on the 14th. The last day for that is 20 August.

Why does the receipt matter? The [college fee receipt](lab/knowledge/fees.md) proves Asha paid the college. The acknowledgement proves she already applied for the certificate. Both pages mention a receipt, but only one explains what the grant office accepts.

## Two more questions from the same week

| Student question | Where to look | What to check |
|---|---|---|
| “My bank debited the fee, but the portal says unpaid. Should I pay again?” | [Fee payments](lab/knowledge/fees.md) | How long to wait and which bank details to keep. |
| “My elective is missing from the exam form. Can I submit it now?” | [Exam registration](lab/knowledge/exams.md) → [Subject corrections](lab/knowledge/subjects.md) | Who can fix the form and what proof to send. |

## What’s Open Knowledge Format?

It’s a way to organise information in plain text files. You can open the whole handbook in a text editor.

- **index.md** lists the main topics.
- **grant.md** explains the rule and links to the exception.
- **exceptions.md** says exactly what to do if the certificate is late.

Open either the grant page or the exception page. The lines between the two `---` markers are called YAML frontmatter. In OKF, each topic needs a `type`, such as `Policy` or `Procedure`. Below that, you write the explanation in Markdown.

## Why start with links?

The author already knows that a pending certificate is an exception to the usual deadline. A link records that relationship once. Every student and every program can follow it.

| What the reader needs | Where to look | What the handbook gives us |
|---|---|---|
| A starting point | `index.md` | The entry for the Access grant mentions missing documents. |
| The general rule | `grant.md` | The form is due on 10 August. A link points to the exception. |
| The full answer | `exceptions.md` | The form and receipt are due by 10 August. The certificate can follow by 20 August. |

Try the [lab](lab/README.md) with a two-page limit. The grant page tells you the application deadline, but the certificate deadline is one link further away. This is one cost of following links with a model. Each page takes another call.

You can check the whole path in a text editor. If the certificate deadline changes, edit the sentence in one place. The next time the lab reads the file it sees the new date.

## When would embeddings help?

Imagine the college has 5,000 pages and a student asks, “My family can’t afford the fees. Is there any support?” They may have no idea the Access grant exists.

1. An embedding model turns each passage into a list of numbers that represents aspects of its meaning.
2. At search time it does the same for the question. The search system looks for passages with similar embeddings.
3. A match might lead directly to the rule or to the grant page. From there, the link still helps us check the exception.

## Which costs less?

| Work involved | Following links in this lab | Adding an embedding index |
|---|---|---|
| Setup | Write clear headings and connect related rules. | Choose passages, generate embeddings and store them. |
| Each question | One model call per page visited, up to three here. | Embed the question, look up matches and read the relevant text. |
| Updates | Edit the file and fix links if it moves. | Also refresh index entries for changed passages. |

For a small handbook we avoid the work of maintaining a separate index. For repeated searches across many pages, finding the right passage first could save model calls. To compare fairly, use the same questions, count how often each method finds the right source and measure time and cost including updates.

## How do I add a rule to the handbook?

1. **Write it once.** Put the hostel refund deadline in `refund.md`.
2. **Link to the rule.** Add `[Hostel refunds](refund.md)` to the index. Leave the deadline on the policy page so it only needs one edit later.
3. **Check the path.** Ask the same refund question before and after adding the link. Check which files the reader opened and which sentence it quoted.

See the [complete example](lab/README.md#can-the-reader-find-a-new-page) for the file contents and the exact link.

## What should change?

The [lab](lab/README.md) runs the linked version. Change a deadline, then add a page without linking it. The first change is immediately visible. The new page stays out of reach until you link it. A search system that indexes every file could find an unlinked page too.

## Further reading

- [Format specification](https://github.com/open-knowledge-format/open-knowledge-format/blob/main/SPEC.md) — Check the concept fields and the role of index.md.

- [Inline links](https://spec.commonmark.org/0.31.2/#inline-link) — Trace how a label points to a document.

- [Mappings](https://yaml.org/spec/1.2.2/) — Read the metadata between the delimiters.

- [Semantic search](https://www.sbert.net/examples/sentence_transformer/applications/semantic-search/README.html) — See how embeddings help when the wording differs.

- [Retrieval and generation](https://arxiv.org/abs/2005.11401) — Compare link navigation with dense retrieval.
