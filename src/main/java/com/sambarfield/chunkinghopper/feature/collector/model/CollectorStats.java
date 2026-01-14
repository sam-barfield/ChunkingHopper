/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.model;

import java.util.Arrays;

public class CollectorStats {
    /*
     * Record the number of items collected per second, using an array
     * of integers to record a full minute. Each collector would use
     * about 240 bytes of memory to store this data.
     */
    private final int[] minuteBucket = new int[60];
    private long lastUpdateSecond = System.currentTimeMillis() / 1000;

    private synchronized void removeStaleStats() {
        long currentSecond = System.currentTimeMillis() / 1000;

        if (currentSecond > lastUpdateSecond) {
            // If more than 60 seconds have passed, remove all stats
            long secondsPassed = currentSecond - lastUpdateSecond;

            if (secondsPassed >= 60) {
                Arrays.fill(minuteBucket, 0);
            } else {
                // Only remove stats for each second missed since the last check
                for (long s = lastUpdateSecond + 1; s <= currentSecond; s++) {
                    minuteBucket[(int) (s % 60)] = 0;
                }
            }

            lastUpdateSecond = currentSecond;
        }
    }

    public synchronized void add(int amount) {
        removeStaleStats();
        minuteBucket[(int) (lastUpdateSecond % 60)] += amount;
    }

    public synchronized Integer getItemsPerSecond() {
        removeStaleStats();
        // (seconds - 1) % 60
        return minuteBucket[(int) ((lastUpdateSecond - 1) % 60)];
    }

    public synchronized Integer getItemsPerMinute() {
        removeStaleStats();

        int total = 0;
        for (int i : minuteBucket) {
            total += i;
        }
        return total;
    }
}
