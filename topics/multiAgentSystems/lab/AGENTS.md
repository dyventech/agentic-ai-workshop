# Supplier review lab

Work from this folder with JDK 21 or newer. Read [README.md](README.md) for the case and commands.

- Start with [Offers.java](src/main/java/shop/Offers.java) and [WorkshopTest.java](src/test/java/shop/WorkshopTest.java). Explain the current rule before changing it.
- Add a test for the requested behaviour. Run `./mvnw test` and identify the failing assertion before editing the rule.
- Keep the original six offers and their expected choices unchanged. Keep expected answers out of the messages sent to the model.
- Run `./mvnw test` again. Check the diff and explain which delivery dates, quantities and confirmation states the change affects.
- Use `./mvnw package` before running the CLI. The `change` and `live` commands require llama.app. Report model results separately from Java tests.

All supplier details are fictional. Keep purchases and messages simulated.
