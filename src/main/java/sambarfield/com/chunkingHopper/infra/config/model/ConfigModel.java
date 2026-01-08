package sambarfield.com.chunkingHopper.infra.config.model;

public record ConfigModel(
        DatabaseSettings database,
        CollectorSettings collector,
        MessageSettings messages
) {}
