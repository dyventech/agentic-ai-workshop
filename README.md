# Agentic AI and Applications

A hands-on workshop on generative AI, language models and agents. Follow a textile order from a customer message to a checked quote, a delivery decision and a supplier review.

## Topics

Each study guide includes worked examples, practice tasks and references for further reading. The labs run independently.

| Study guide | Objective | Slides | Lab | Hours |
|---|---|---|---|---:|
| [Prompt engineering](topics/promptEngineering/README.md) | Extract multilingual orders and find lost details. | [Deck](topics/promptEngineering/slides/slides.md) | [Run](topics/promptEngineering/lab/README.md) | 3 |
| [Generative AI](topics/generativeAI/README.md) | Test conversation history, sampling, language and images. | [Deck](topics/generativeAI/slides/slides.md) | [Run](topics/generativeAI/lab/README.md) | 6 |
| [LLMs for agents](topics/llmsForAgents/README.md) | Verify tool arguments and calculate a quote. | [Deck](topics/llmsForAgents/slides/slides.md) | [Run](topics/llmsForAgents/lab/README.md) | 5 |
| [Agentic AI](topics/agenticAI/README.md) | Choose a next action, retry a lookup and stop safely. | [Deck](topics/agenticAI/slides/slides.md) | [Run](topics/agenticAI/lab/README.md) | 4 |
| [Multi-agent systems](topics/multiAgentSystems/README.md) | Compare a planner, a second pass and a reviewer. | [Deck](topics/multiAgentSystems/slides/slides.md) | [Run](topics/multiAgentSystems/lab/README.md) | 4 |

The final session includes a coding-agent exercise and a small language model trial for the shop.

## Download the slides

[Download the latest slides (ZIP)](https://github.com/dyventech/agentic-ai-workshop/releases/latest/download/workshop-slides.zip). The archive contains one PDF per topic, numbered in teaching order.

Publishing a GitHub release attaches the ZIP automatically. Pushing a version tag such as `0.0.2` or `v0.0.2` also creates the release if needed.

For a preview, open [Workshop slides](https://github.com/dyventech/agentic-ai-workshop/actions/workflows/slides.yml), choose **Run workflow** on `main` and leave the release tag blank. Download the `workshop-slides` artifact when the run finishes.

To fill in a missing ZIP, run the workflow on `main` and enter the existing release tag in the input. The workflow builds the slides from that tag and leaves any existing ZIP untouched. Running directly on a tag uses the workflow version saved in that tag.

## Start the slides

With Node.js and npm installed, run these commands from the project root. Replace `promptEngineering` with the topic folder you want.

```sh
cd topics/promptEngineering/slides
npm ci
npm run dev
```

Run `npm ci` once per deck. For slide preview and build only, you can skip the browser download with `PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 npm ci` in a POSIX shell. Edit `slides.md` to update the preview.

## Run a lab

Use JDK 21 or newer. In [llama.app](https://llama.app/), download a chat model and start the local API. For the image exercise choose a vision model. For quotes choose a model with tool calling.

One candidate for the workshop is [Qwen3.5-4B GGUF](https://huggingface.co/unsloth/Qwen3.5-4B-GGUF). Try the `UD-Q4_K_XL` variant with its vision projector. Check image input and tool calling on your machine before class.

In a terminal, list the available models and copy the exact `id` from the response into `LLM_MODEL`.

```sh
curl -fsS http://localhost:9931/v1/models
export LLM_MODEL='your-model-id'
cd topics/promptEngineering/lab
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar structured o02
```

On Windows use PowerShell with `$env:LLM_MODEL = 'your-model-id'` and `.\mvnw.cmd package`. Keep the same terminal for subsequent runs. Each lab also runs its main experiment with no arguments.

The first build downloads dependencies. Inference runs locally through the [Quarkus OpenAI-compatible client](https://docs.quarkiverse.io/quarkus-langchain4j/dev/openai-chat-model.html) at `http://localhost:9931/v1/`. No OpenAI account is needed. Set `LLM_API_KEY` only if you enabled authentication. Changing `LLM_BASE_URL` sends lab inputs to the selected server.

## References

- [Module plan](ref-docs/AgenticAI-CCE-ThPrHoursDistribution-Lecture-Lab-Planning.pdf)
- [Practical list](ref-docs/AgenticAI-CCE-ThPrHoursDistribution-PracticalList.pdf)
