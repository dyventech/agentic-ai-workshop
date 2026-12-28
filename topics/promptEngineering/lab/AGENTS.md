# Prompt engineering lab

Run commands from this directory. Read [README.md](README.md) for the experiments.

- Use the Maven wrapper and JDK 21 or newer. Keep the CLI runnable without an IDE.
- Edit the prompt fragments in `prompts/` for prompt experiments. Change one variable at a time.
- Preserve the distinction between schema validity, agreement with the key and business usefulness. Do not change the benchmark to improve a run.
- Use fictional messages. Avoid committing local settings and generated logs.
- Run `./mvnw test` for code changes. Rehearse with llama.app and LLM_MODEL set, then run `./mvnw package` and `java -jar target/quarkus-app/quarkus-run.jar structured o02`. Report model checks separately.
