package shop;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RequestHistory implements ChatModelListener {
    @Override public void onRequest(ChatModelRequestContext context) {
        if (!Boolean.getBoolean("history")) return;
        System.out.println("Request history (text only)");
        for (var message : context.chatRequest().messages()) {
            if (message instanceof UserMessage user && user.hasSingleText())
                System.out.println("  User: " + user.singleText().lines().findFirst().orElse(""));
            if (message instanceof AiMessage ai)
                System.out.println("  Assistant: " + ai.text());
        }
    }
}
