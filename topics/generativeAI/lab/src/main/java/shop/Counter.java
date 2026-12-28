package shop;

import dev.langchain4j.data.image.Image;
import dev.langchain4j.service.*;
import io.quarkiverse.langchain4j.ImageUrl;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@RegisterAiService
public interface Counter {
    record Draft(String item, Integer pieces, String colour, String deadline, String question) {
        public Draft {
            if (pieces != null && pieces < 1) throw new IllegalArgumentException("Invalid count");
            boolean missing = item == null || item.isBlank() || pieces == null || colour == null || colour.isBlank();
            if (missing && (question == null || question.codePoints().noneMatch(Character::isLetter)))
                throw new IllegalArgumentException("Incomplete order needs a question");
        }
    }
    record Label(String sku, String size, Integer pieces) {
        public Label {
            if (pieces != null && pieces < 1) throw new IllegalArgumentException("Invalid count");
            if ((sku == null || sku.isBlank()) && (size == null || size.isBlank()) && pieces == null)
                throw new IllegalArgumentException("Unreadable label");
        }
    }

    @SystemMessage("""
            Update a textile order draft. Keep unchanged details and apply corrections.
            Convert dozens to pieces. Use English. Use null for missing details.
            Ask a concise question only if the item, quantity or colour is unknown.
            Otherwise return null for question. Never claim the order was placed.
            """)
    Result<Draft> reply(@MemoryId String conversation, @UserMessage String message);

    @UserMessage("Read the packing slip. Leave illegible values null.")
    Label read(@MemoryId String conversation, @ImageUrl Image label);
}
