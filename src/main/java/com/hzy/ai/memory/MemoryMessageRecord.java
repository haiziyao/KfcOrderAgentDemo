package com.hzy.ai.memory;

import lombok.Data;
import lombok.Getter;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

@Data
class MemoryMessageRecord {

        private String type;

        private String text;

        public MemoryMessageRecord() {
        }

        public MemoryMessageRecord(String type, String text) {
            this.type = type;
            this.text = text;
        }

    public static MemoryMessageRecord toRecord(Message message) {
        if (message == null) {
            return null;
        }

        if (message instanceof UserMessage) {
            return new MemoryMessageRecord("user", message.getText());
        }
        if (message instanceof AssistantMessage) {
            return new MemoryMessageRecord("assistant", message.getText());
        }
        if (message instanceof SystemMessage) {
            return new MemoryMessageRecord("system", message.getText());
        }

        return null;
    }

    public static Message toMessage(MemoryMessageRecord record) {
        if (record == null || record.getType() == null || record.getText() == null) {
            return null;
        }

        return switch (record.getType()) {
            case "user" -> new UserMessage(record.getText());
            case "assistant" -> new AssistantMessage(record.getText());
            case "system" -> new SystemMessage(record.getText());
            default -> null;
        };
    }
}