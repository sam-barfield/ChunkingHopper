package sambarfield.com.chunkingHopper.infra.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;

import sambarfield.com.chunkingHopper.infra.config.model.ConfigModel;
import sambarfield.com.chunkingHopper.infra.config.model.MessageModel;

import java.io.File;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class ConfigurationService {

    private final ChunkingHopper plugin;
    private ConfigModel config;
    private MessageModel messages;

    public ConfigurationService(ChunkingHopper plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.config = load(ConfigModel.class, "config.yml");
        this.messages = load(MessageModel.class, "messages.yml");
        plugin.getLogger().info("Configuration loaded successfully.");
    }

    // Loads a configuration file into a record model
    private <T> T load(Class<T> clazz, String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);

        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }

        YamlConfigurationLoader loader = createLoader(file.toPath());
        try {
            CommentedConfigurationNode root = loader.load();
            T model = root.get(clazz);

            if (model == null) {
                throw new ConfigurateException("Configuration file " + file.getName() + " null after loading!");
            }

            // Add any new keys to users config
            root.set(clazz, model);
            loader.save(root);

            return model;
        } catch (ConfigurateException e) {
            plugin.getLogger().severe("Failed to load " + fileName + "!");
            throw new RuntimeException(e);
        }
    }

    // Deserialize values into MiniMessage components
    private final TypeSerializer<Component> componentSerializer = new TypeSerializer<>() {
        @Override
        public Component deserialize(@NonNull Type type, ConfigurationNode node) {
            String val = node.getString();
            return val == null ? Component.empty() : MiniMessage.miniMessage().deserialize(val);
        }

        @Override
        public void serialize(@NonNull Type type, Component obj, @NonNull ConfigurationNode node) throws SerializationException {
            if (obj == null) {
                node.set(null);
            } else {
                // Turn MiniMessage back into a string when saving
                node.set(MiniMessage.miniMessage().serialize(obj));
            }
        }
    };

    private YamlConfigurationLoader createLoader(Path filePath) {
        return YamlConfigurationLoader.builder()
                .path(filePath)
                .nodeStyle(NodeStyle.BLOCK)
                .indent(2)
                .defaultOptions(opts -> opts.serializers(build ->
                        build.register(Component.class, componentSerializer)
                ))
                .build();
    }

    public ConfigModel getConfig() { return config; }

    public MessageModel getMessages() { return messages; }

    // Still need parsing helpers to support placeholders
    public Component parse(String raw, TagResolver... resolvers) {
        return MiniMessage.miniMessage().deserialize(raw, resolvers);
    }

    public List<Component> parseList(List<String> rawList, TagResolver... resolvers) {
        return rawList.stream()
                .map(line -> parse(line, resolvers))
                .collect(Collectors.toList());
    }
}
