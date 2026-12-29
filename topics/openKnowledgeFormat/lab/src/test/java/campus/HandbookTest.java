package campus;

import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static campus.Reader.Action.*;
import static org.junit.jupiter.api.Assertions.*;

class HandbookTest {
    static String run(Reader.Step... steps) throws Exception {
        var it = java.util.List.of(steps).iterator();
        return Lab.lookup(Path.of("knowledge"), (q,p) -> it.next(), "When?");
    }

    @Test void linkedException() throws Exception {
        String line = Files.readAllLines(Path.of("knowledge/exceptions.md")).stream()
                .filter(text -> text.startsWith("If your income certificate is pending,"))
                .findFirst().orElseThrow();
        assertEquals(line + " [exceptions.md]", run(new Reader.Step(FOLLOW,"grant.md"),
                new Reader.Step(FOLLOW,"exceptions.md"), new Reader.Step(QUOTE,line)));
    }

    @Test void receiptMustComeFromThePageBeingRead() throws Exception {
        String receipt = "Use the acknowledgement receipt from the office where you applied for your income certificate.";
        assertEquals(receipt + " [exceptions.md]", run(new Reader.Step(FOLLOW,"grant.md"),
                new Reader.Step(FOLLOW,"exceptions.md"), new Reader.Step(QUOTE,receipt)));
        assertEquals("The quoted sentence does not match the page.", run(
                new Reader.Step(FOLLOW,"fees.md"), new Reader.Step(QUOTE,receipt)));
    }

    @Test void missingElective() throws Exception {
        String line = "If an elective is missing from your exam form, send your department coordinator "
                + "the subject code and your elective approval email.";
        assertEquals(line + " [subjects.md]", run(new Reader.Step(FOLLOW,"exams.md"),
                new Reader.Step(FOLLOW,"subjects.md"), new Reader.Step(QUOTE,line)));
    }

    @Test void unsupported() throws Exception {
        assertEquals("This page has no such link.", run(new Reader.Step(FOLLOW,"../secret.md")));
        assertEquals("This page has no such link.", run(new Reader.Step(FOLLOW,"exceptions.md")));
        assertEquals("The quoted sentence does not match the page.", run(new Reader.Step(FOLLOW,"grant.md"),
                new Reader.Step(QUOTE,"Apply tomorrow.")));
        assertEquals("I could not find a rule that answers this question.", run(new Reader.Step(UNKNOWN,"")));
    }

    @Test void cycleAndMissing(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("index.md"), "[Loop](index.md) [Gone](gone.md)");
        assertTrue(Lab.lookup(root,(q,p)->new Reader.Step(FOLLOW,"index.md"),"").startsWith("Stopped"));
        assertEquals("Broken link: gone.md", Lab.lookup(root,(q,p)->new Reader.Step(FOLLOW,"gone.md"),""));
    }

    @Test void twoPagesMissTheException() throws Exception {
        var path = java.util.List.of("grant.md", "exceptions.md").iterator();
        assertEquals("Page limit reached before opening exceptions.md",
                Lab.lookup(Path.of("knowledge"), (q,p) -> new Reader.Step(FOLLOW,path.next()), "When?", 2));
    }
}
