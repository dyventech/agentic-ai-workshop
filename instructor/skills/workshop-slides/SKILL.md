---
name: workshop-slides
description: Create or revise Slidev decks for this workshop, including live exercises, speaker notes and projection checks.
---

# Build a workshop deck

1. Find the objective in the root README and inspect the matching practical. Check the actual inputs, commands and expected fields before writing a demo. If the practical is planned, identify mock results in the deck.
2. Use `topics/promptEngineering/slides/slides.md` as a visual reference. Reuse `style.css`, `global-bottom.vue` and the brand assets. Use `topics/<topic>/slides/slides.md` next to `topics/<topic>/lab/`.
3. Open with a realistic task. Let the audience predict an outcome, reveal the result and try one change. Introduce theory where it explains a decision. Keep detailed timing, transitions and model prerequisites in Slidev notes.
4. Show the real consequence of a mistake. In P1, compare the original “size L” request with the seven-field record and ask what the warehouse can pack. Mark partial records as excerpts. Compare demo commands with the lab CLI, including required flags and any external side effects.
5. From the topic’s `slides/` directory, run `npm run build` and check that the package scripts target the edited deck.
6. Preview changed slides at projector size. Check click reveals, clipping, Gujarati glyphs, code legibility and the footer. Distinguish a successful build from a visual check. Report the deck path and preview command.
