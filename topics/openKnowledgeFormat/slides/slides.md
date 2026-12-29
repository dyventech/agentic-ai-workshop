---
theme: default
title: Do we need embeddings for this handbook?
info: Agentic AI and Applications · Open Knowledge Format
colorSchema: light
fonts:
  sans: Schibsted Grotesk
  serif: Gloock
  mono: JetBrains Mono
transition: fade-out
mdc: true
layout: cover
class: night
---

<div class="kicker">06 / Open Knowledge Format</div>
<h1 class="display">Do we need<br>embeddings here?</h1>
<div class="sub">Finding a rule in a college handbook with Open Knowledge Format</div>
<div class="logo-h" style="position:absolute;left:3.2rem;bottom:2rem;color:var(--butter)"></div>

---

<div class="kicker">Asha writes to the college office</div>

# Today is 9 August

<div class="bubble">My income certificate won’t be ready till the 14th. Can I still apply for the Access grant?</div>

<div class="pair">
  <div class="ticket"><small>Application closes</small>10 August</div>
  <div class="ticket yellow"><small>Certificate ready</small>14 August</div>
</div>

<div class="note moss">Can the student still apply? Where would you check?</div>

<!--
Ask for a reply in one sentence. Then ask where students would check it.
-->

---

<div class="kicker">Finding the same rule two ways</div>

# How would you find the answer?

<div class="pair">
  <div class="ticket"><small>Follow links</small>Open the grant policy. Follow the link for students waiting for a certificate.</div>
  <div class="ticket yellow"><small>Search by meaning</small>Find passages that sound like the question. Check which one covers a late certificate.</div>
</div>

<div class="note moss">If the handbook already links the two rules, what would a search index add?</div>

<!--
Ask students to locate the rule manually. The next slide shows what the handbook says. We have not run an embedding search.
-->

---

<div class="kicker">The rule for a pending certificate</div>

# Yes, if you apply by 10 August

<div class="pair">
  <div class="ticket"><small>By 10 August</small>Submit the form and certificate application receipt.</div>
  <div class="ticket yellow"><small>By 20 August</small>Upload the income certificate.</div>
</div>

<div class="bubble agent mt-8">Yes, you can upload the certificate on the 14th. Send your form and acknowledgement by tomorrow.</div>

<div class="note moss">What could go wrong if we only mention the 20th?</div>

---

<div class="kicker">Asha’s follow-up question</div>

# “Which receipt do I upload?”

<div class="bubble">I paid my college fees and applied for the certificate last week. I have two receipts.</div>

<div class="pair">
  <div class="ticket"><small>fees.md</small>The college receipt shows how much Asha paid.</div>
  <div class="ticket yellow"><small>exceptions.md</small>The acknowledgement shows she applied for the certificate.</div>
</div>

<div class="note moss">Which one proves what the grant office needs to know?</div>

<!--
Ask students to find the heading “Which receipt do I need?” and name the three details on the acknowledgement.
-->

---

<div class="kicker">Open Knowledge Format (OKF)</div>

# Why split the handbook into files?

<div class="lead">Imagine the college moves the certificate deadline to 22 August.</div>

<div class="pair">
  <div class="ticket"><small>Three copies of the rule</small>Edit all three pages. Miss one and students see two different dates.</div>
  <div class="ticket yellow"><small>One rule with links</small>Edit exceptions.md once. Every link leads to the new date.</div>
</div>

<div class="note moss">Which page should explain what counts as a valid receipt?</div>

---

<div class="kicker">Open Knowledge Format (OKF)</div>

# How do we store these rules?

<div class="lead">OKF uses Markdown files that both people and programs can read.</div>

```md
---
type: Policy
title: Access grant
---

The standard Access grant deadline is 10 August.

See [document exceptions](exceptions.md).
```

- **YAML frontmatter** gives the page a type and title.
- **Markdown** holds the rule and a link to the exception.

<!--
Show the full file with its description. Explain that type is required on a concept and that the fields use YAML.
-->

---

<div class="kicker">Reading the handbook</div>

# Why are links enough here?

<div class="flow"><div class="box">index.md</div><span class="arrow">→</span><div class="box">grant.md</div><span class="arrow">→</span><div class="box butter">exceptions.md</div></div>

- **The question names the grant.** The index has an entry for it.
- **The author knows the exception.** The grant page links directly to it.
- **The answer is easy to check.** Open the last file and read both dates.

<div class="note moss">You can follow this path in a text editor. The lab automates the same steps.</div>

---

<div class="kicker">Search by meaning</div>

# What would embeddings add?

<div class="bubble">My family can’t afford the fees. Is there any support?</div>

- **Before a search**, turn each passage into a list of numbers called an embedding.
- **At search time**, do the same for the question and compare the lists.
- **Read the closest matches.** “Access grant” might come up even though the student never used those words.

<!--
This is an illustration. A passage can be similar to the question and still omit the relevant exception. An embedding search can also find the exception directly.
-->

---

<div class="kicker">Try it / openKnowledgeFormat/lab</div>

# Which files did it read?

```sh
./mvnw package
java -Dpages=2 -jar target/quarkus-app/quarkus-run.jar
java -jar target/quarkus-app/quarkus-run.jar
```

<div class="workrows">
  <div><b>Two pages</b><span>Which deadline can you see? Which file lies just beyond the limit?</span></div>
  <div><b>Three pages</b><span>Check the quote against exceptions.md. What did the extra call buy you?</span></div>
</div>

<div class="note moss">What could go wrong if we stopped at the grant page?</div>

<!--
Use the general chat model. After the two runs change the certificate date to 22 August and rerun without a limit override. Restore the date afterwards.
-->

---

<div class="kicker">Maintaining the handbook</div>

# What happens after an edit?

<div class="lead">The certificate deadline moved from 20 August to 22 August.</div>

<div class="workrows">
  <div><b>Linked files</b><span>Edit exceptions.md. The next read picks up the new date through the same link.</span></div>
  <div><b>Saved embeddings</b><span>Refresh the changed passage in the search index. The rest can usually stay as it is.</span></div>
</div>

<div class="note moss">If the rule moves to a new filename, what else needs updating?</div>

<!--
Embedding systems may automate updates. A stale vector can affect retrieval even if the system fetches fresh text at read time.
-->

---

<div class="kicker">Try it / Write the rule</div>

# How do we add a refund policy?

<div class="lead">Save this fictional policy in knowledge/refund.md.</div>

```md
---
type: Policy
title: Hostel refunds
---

# Hostel refunds

Students can request a hostel refund within seven days of payment.
```

- **One file** gives the college one place to update the deadline.
- **A clear title** tells readers which kind of refund the rule covers.

---

<div class="kicker">Try it / Connect the rule</div>

# Can the reader find the new page?

<div class="lead">Run this before linking the file.</div>

```sh
java -jar target/quarkus-app/quarkus-run.jar "Can I get a hostel refund?"
```

<div class="lead mt-7">Add this line to knowledge/index.md, then run the same command.</div>

```md
- [Hostel refunds](refund.md) — when to request a refund
```

<div class="pair">
  <div class="ticket"><small>Before the link</small>The file exists, but the reader has no path to it.</div>
  <div class="ticket yellow"><small>After the link</small>Look for refund.md and the seven-day rule.</div>
</div>

---

<div class="kicker">Choosing a starting point</div>

# When is the extra work worth it?

<div class="workrows">
  <div><b>Start with links</b><span>A short handbook, clear headings and known exceptions. Keep links current and count the pages read per question.</span></div>
  <div><b>Add search</b><span>Thousands of pages or many ways to ask the same thing. Allow for building, storing and updating embeddings.</span></div>
  <div><b>Use both</b><span>Search for “help with fees” to find the grant. Follow its links to check the exact paperwork.</span></div>
</div>

<div class="note moss">Compare correct answers, time and cost on the same questions.</div>

<!--
This lab makes a model call for each visited page. Many repeated queries could make an index worthwhile. No cost comparison has been measured here.
-->

---
layout: default
class: reading-page
---

<div class="kicker">06 / Open Knowledge Format</div>
<h1>Further reading</h1>
<nav class="reading-nav" aria-label="Topic resources">
  <a href="https://github.com/dyventech/agentic-ai-workshop/tree/main/topics/openKnowledgeFormat/lab" target="_blank" rel="noopener noreferrer" @click.stop>Lab code ↗</a>
  <a href="https://github.com/dyventech/agentic-ai-workshop/blob/main/topics/openKnowledgeFormat/README.md#further-reading" target="_blank" rel="noopener noreferrer" @click.stop>All references ↗</a>
</nav>

<div class="reading-row">
  <div><small>OKF</small><a class="reading-link" href="https://github.com/open-knowledge-format/open-knowledge-format/blob/main/SPEC.md" target="_blank" rel="noopener noreferrer" @click.stop>Format specification ↗</a></div>
  <span>Check the concept fields and the role of index.md.</span>
</div>
<div class="reading-row">
  <div><small>CommonMark</small><a class="reading-link" href="https://spec.commonmark.org/0.31.2/#inline-link" target="_blank" rel="noopener noreferrer" @click.stop>Inline links ↗</a></div>
  <span>Trace how a label points to a document.</span>
</div>
<div class="reading-row">
  <div><small>YAML</small><a class="reading-link" href="https://yaml.org/spec/1.2.2/" target="_blank" rel="noopener noreferrer" @click.stop>Mappings ↗</a></div>
  <span>Read the metadata between the delimiters.</span>
</div>
<div class="reading-row">
  <div><small>Sentence Transformers</small><a class="reading-link" href="https://www.sbert.net/examples/sentence_transformer/applications/semantic-search/README.html" target="_blank" rel="noopener noreferrer" @click.stop>Semantic search ↗</a></div>
  <span>See how embeddings help when the wording differs.</span>
</div>
<div class="reading-row">
  <div><small>Lewis et al.</small><a class="reading-link" href="https://arxiv.org/abs/2005.11401" target="_blank" rel="noopener noreferrer" @click.stop>Retrieval and generation ↗</a></div>
  <span>Compare link navigation with dense retrieval.</span>
</div>
