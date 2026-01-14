/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.trust;

import com.sambarfield.chunkinghopper.feature.trust.persistence.TrustRepository;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TrustService {
    private final TrustRepository repository;

    private Map<UUID, Set<UUID>> ownerTrustMap = new ConcurrentHashMap<>();

    public TrustService(TrustRepository repository) {
        this.repository = repository;
    }

    public void loadTrust() {
        ownerTrustMap = repository.loadTrustedPlayers();
    }

    public void addTrust(UUID owner, UUID player) {
        ownerTrustMap.computeIfAbsent(owner, k -> new HashSet<>())
                .add(player);
        repository.addTrust(owner, player);
    }

    public void removeTrust(UUID owner, UUID player) {
        Set<UUID> trusted = ownerTrustMap.get(owner);
        if (trusted != null) {
            trusted.remove(player);

            if (trusted.isEmpty()) {
                ownerTrustMap.remove(owner);
            }
        }
        repository.removeTrust(owner, player);
    }

    public void resetTrust(UUID owner) {
        ownerTrustMap.remove(owner);
        repository.resetTrust(owner);
    }

    public boolean isTrusted(UUID owner, UUID player) {
        if (owner.equals(player)) return true;
        Set<UUID> trusted = ownerTrustMap.get(owner);
        return trusted != null && trusted.contains(player);
    }
}
