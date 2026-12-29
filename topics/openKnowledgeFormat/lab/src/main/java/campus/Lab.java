package campus;

import io.quarkus.runtime.*;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject Reader reader;

    // This handbook uses only flat, lowercase Markdown filenames and inline links.
    static final Pattern LINK = Pattern.compile("\\[[^]]+\\]\\(([a-z-]+\\.md)\\)");

    static String lookup(Path root, Reader reader, String question) throws IOException {
        return lookup(root, reader, question, 3);
    }

    static String lookup(Path root, Reader reader, String question, int maxPages) throws IOException {
        String file = "index.md";
        Set<String> visited = new LinkedHashSet<>();
        while (visited.size() < maxPages) {
            if (!visited.add(file)) return "Stopped at a repeated page: " + file;
            Path path = root.resolve(file);
            if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) return "Broken link: " + file;
            String page = Files.readString(path);
            System.out.println("Reading " + file);
            var step = reader.read(question, page);
            if (step == null || step.action() == null) return "Invalid step";
            String value = step.value();
            switch (step.action()) {
                case UNKNOWN -> { return "I could not find a rule that answers this question."; }
                case QUOTE -> {
                    boolean exact = !file.equals("index.md") && page.lines()
                            .filter(line -> line.matches("[A-Z].*[.!?]") && !line.contains("]("))
                            .anyMatch(line -> line.equals(value));
                    return exact ? value + " [" + file + "]" : "The quoted sentence does not match the page.";
                }
                case FOLLOW -> {
                    if (LINK.matcher(page).results().noneMatch(m -> m.group(1).equals(value)))
                        return "This page has no such link.";
                    file = value;
                }
            }
        }
        return "Page limit reached before opening " + file;
    }

    public int run(String... args) {
        String question = args.length == 0
                ? "My income certificate is pending. When must I upload it for the Access grant?"
                : String.join(" ", args);
        System.out.println(question);
        try {
            int limit = Integer.getInteger("pages", 3);
            if (limit < 1 || limit > 3) {
                System.err.println("Choose a page limit from 1 to 3.");
                return 2;
            }
            System.out.println(lookup(Path.of("knowledge"), reader, question, limit));
            return 0;
        } catch (IOException e) {
            System.err.println("Cannot read handbook: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Could not read the model’s reply. Check llama.app, LLM_MODEL and structured output. "
                    + e.getClass().getSimpleName());
        }
        return 1;
    }
}
