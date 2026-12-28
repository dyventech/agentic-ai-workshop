---
name: workshop-rehearsal
description: Rehearse the workshop, verify slide and lab consistency, and identify blockers before presenting.
---

# Rehearse a session

Pair `topics/<topic>/slides/slides.md` with `topics/<topic>/lab/README.md`. Check setup commands from the workshop root and exercise commands from the lab directory. For a readiness review, report findings without editing teaching materials. If fixes are requested, rerun affected checks.

1. Follow the student path from a clean starting directory. Check required runtimes, package scripts, relative paths, model configuration presence and any live dependencies. Do not print secret values.
2. Build the selected deck. Walk through live cues and compare each command and example with the runnable lab. Check placeholder QR codes, missing assets and presentation readability. Keep hidden instructor cases off the projected screen.
3. Follow the root README to verify llama.app and set LLM_MODEL. Run `./mvnw package` then `java -jar target/quarkus-app/quarkus-run.jar` in each lab. Check image input and tool calling with suitable models. Record any untested paths separately.
4. Verify that an unavailable model stops the run clearly. Keep test fixtures separate from measured model outputs.
5. Return a short readiness verdict, blockers with file locations and the exact launch commands. Report only measured timings.
