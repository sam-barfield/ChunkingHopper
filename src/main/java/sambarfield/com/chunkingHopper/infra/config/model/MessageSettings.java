package sambarfield.com.chunkingHopper.infra.config.model;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.Map;

public record MessageSettings(Map<String, String> messages) {

    public String getRaw(String key) {
        return messages.getOrDefault(key, "<red>Missing message: " + key);
    }

    public Component get(String key) {
        return MiniMessage.miniMessage().deserialize(getRaw(key));
    }

    public Component get(String key, TagResolver... placeholders) {
        return MiniMessage.miniMessage().deserialize(getRaw(key), placeholders);
    }
}
