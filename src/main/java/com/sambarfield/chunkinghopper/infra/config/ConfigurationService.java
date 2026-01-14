/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.infra.config.model.ConfigModel;
import com.sambarfield.chunkinghopper.infra.config.model.MessageModel;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConfigurationService {

    private final ChunkingHopper plugin;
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

        // Create a config file if it doesn't exist
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }

        YamlConfigurationLoader userLoader = createUserLoader(file.toPath());
        YamlConfigurationLoader defaultLoader = createDefaultLoader(fileName);

        try {
            // Load the config file on the server
            ConfigurationNode userNode = userLoader.load();
            // Load the default file from the plugin
            ConfigurationNode defaultNode = defaultLoader.load();

            // Add in missing fields if there are any by merging
            userNode.mergeFrom(defaultNode);

            T model = userNode.get(clazz);

            if (model == null) {
                throw new ConfigurateException("Configuration file " + file.getName() + " null after loading!");
            }

            userLoader.save(userNode);

            return model;
        } catch (ConfigurateException e) {
            plugin.getLogger().severe("Failed to load " + fileName + "!");
            throw new RuntimeException(e);
        }
    }

    private YamlConfigurationLoader createUserLoader(Path filePath) {
        return YamlConfigurationLoader.builder()
                .path(filePath)
                .nodeStyle(NodeStyle.BLOCK)
                .indent(2)
                .defaultOptions(opts -> opts.serializers(build ->
                        build.register(Component.class, componentSerializer)
                ))
                .build();
    }

    private YamlConfigurationLoader createDefaultLoader(String file) {
        return YamlConfigurationLoader.builder()
                .source(() -> new BufferedReader(new InputStreamReader(
                        Objects.requireNonNull(plugin.getResource(file)))
                ))
                .nodeStyle(NodeStyle.BLOCK)
                .indent(2)
                .defaultOptions(opts -> opts.serializers(build ->
                        build.register(Component.class, componentSerializer)
                ))
                .build();
    }


    public ConfigModel getConfig() {
        return config;
    }

    public MessageModel getMessages() {
        return messages;
    }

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
