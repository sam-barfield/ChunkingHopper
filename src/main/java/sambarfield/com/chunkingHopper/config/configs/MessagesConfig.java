package sambarfield.com.chunkingHopper.config.configs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;

public record MessagesConfig(ConfigurationSection section) {

    public String getRawMessage(String key) {
        return section.getString(key);
    }

    public Component getComponent(String key) {
        return MiniMessage.miniMessage().deserialize(getRawMessage(key));
    }

    public Component getComponent(String key, TagResolver... placeholders) {
        return MiniMessage.miniMessage().deserialize(getRawMessage(key), placeholders);
    }
}
