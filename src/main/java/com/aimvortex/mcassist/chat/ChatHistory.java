package com.aimvortex.mcassist.chat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ChatHistory {
    public record ChatLine(String role, String content) {
    }

    private static final int MAX_MESSAGES = 40;
    private static final CopyOnWriteArrayList<ChatLine> MESSAGES = new CopyOnWriteArrayList<>();

    private ChatHistory() {
    }

    public static void add(String role, String content) {
        MESSAGES.add(new ChatLine(role, content));
        while (MESSAGES.size() > MAX_MESSAGES) {
            MESSAGES.remove(0);
        }
    }

    public static List<ChatLine> snapshot() {
        return Collections.unmodifiableList(new ArrayList<>(MESSAGES));
    }

    public static void clear() {
        MESSAGES.clear();
    }
}
