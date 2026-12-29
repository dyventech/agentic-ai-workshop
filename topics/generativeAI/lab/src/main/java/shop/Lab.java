package shop;

import dev.langchain4j.data.message.ImageContent;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import java.nio.file.Path;
import java.util.List;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject Counter counter;

    record Turn(String chat, String message) {}

    static final List<Turn> TURNS = List.of(
        new Turn("fresh", "Actually, make it two dozen."),
        new Turn("A", "10 red shirts by Friday."),
        new Turn("B", "6 blue towels for Monday."),
        new Turn("A", "Actually, make it two dozen."),
        new Turn("B", "Summarise my order."),
        new Turn("A-new", "Same colour again."));

    // A shift change. The customer repeats the same correction on a new phone.
    static final List<Turn> HANDOVER = List.of(
        new Turn("counter", "Please keep 18 navy shirts for the hotel staff. We need them on Friday."),
        new Turn("counter", "Make that 24. Keep the colour and day the same."),
        new Turn("phone", "Make that 24. Keep the colour and day the same."),
        new Turn("phone", "These are the navy shirts for the hotel staff, due Friday."));

    static final List<String> TRANSLATIONS = List.of(
        "Send 20 white shirts tomorrow.",
        "Kal 20 safed shirt bhejo.",
        "કાલે 20 સફેદ શર્ટ મોકલજો.");

    private void ask(String chat, String text) {
        var result = counter.reply(chat, text);
        var tokens = result.tokenUsage();
        System.out.printf("[%s] %s → %s%nInput tokens: %s%n", chat, text, result.content(),
                tokens == null ? "unknown" : tokens.inputTokenCount());
    }

    @Override
    public int run(String... args) {
        String mode = args.length == 0 ? "chat" : args[0];
        try {
            switch (mode) {
                case "chat" -> TURNS.forEach(t -> ask(t.chat(), t.message()));
                case "handover" -> HANDOVER.forEach(t -> ask(t.chat(), t.message()));
                case "languages" -> {
                    for (int i = 0; i < TRANSLATIONS.size(); i++)
                        ask("language-" + i, TRANSLATIONS.get(i));
                }
                case "sample" -> {
                    for (int i = 0; i < 3; i++) ask("trial-" + i, TURNS.getFirst().message());
                }
                case "vision" -> {
                    var label = ImageContent.from(Path.of("label.png"), "image/png");
                    System.out.println(counter.read("label", label.image()));
                }
                default -> { System.err.println("Use chat, handover, languages, sample or vision."); return 2; }
            }
            return 0;
        } catch (RuntimeException e) {
            System.err.println("Check llama.app, LLM_MODEL, model capabilities and input files. " + e.getClass().getSimpleName());
            return 1;
        }
    }
}
