/*
 * Copyright 2025 ExperimentalIdea
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * */
package com.experimentalidea.replaypacketcleaner.job.listener;

import com.experimentalidea.replaypacketcleaner.util.IntArrayList;
import com.experimentalidea.replaypacketcleaner.job.PacketInserter;
import com.experimentalidea.replaypacketcleaner.packet.*;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketHandler;
import com.experimentalidea.replaypacketcleaner.packet.listener.*;
import com.experimentalidea.replaypacketcleaner.protocol.EntityType;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.util.Objects;

public class WeatherChanger implements PacketListener {

    /**
     * Creates {@link PacketListener} that fixes the weather to a set state.
     * TODO: Need to implement feature to remove lighting strikes.
     *
     * @param isRaining              Set if it should or should not be raining.
     * @param rainLevel              The rain level. A value ranging from 0.0 to 1.0. Ignored if isRaining is false.
     * @param thunderLevel           The thunder level. A value ranging from 0.0 to 1.0. Ignored if isRaining is false.
     * @param removeLightningStrikes If true removed lightning bolts that appear in the replay.
     */
    public WeatherChanger(PacketInserter packetInserter, boolean isRaining, float rainLevel, float thunderLevel, boolean removeLightningStrikes) {
        Objects.requireNonNull(packetInserter, "PacketInserter cannot be null");
        this.packetInserter = packetInserter;
        this.isRaining = isRaining;
        this.rainLevel = Math.clamp(rainLevel, 0.0F, 1.0F);
        this.thunderLevel = Math.clamp(thunderLevel, 0.0F, 1.0F);
        ;
        this.removeLightningStrikes = removeLightningStrikes;
    }

    private final PacketInserter packetInserter;

    private final boolean isRaining;
    private final float rainLevel;
    private final float thunderLevel;
    private final boolean removeLightningStrikes;

    // A list to track currently active lighting strike entities
    private final IntArrayList lightningStrikeEntityIDs = new IntArrayList(32);


    // Set the weather state at the start of the replay.
    @PacketHandler(limit = {PacketType.Play.LOGIN})
    public void onLoginPacket(UnimplementedPacket packet) {
        if (this.isRaining) {
            this.packetInserter.insertPacketNext(new GameEventPacket(0, 0, GameEventPacket.GameEventType.BEGIN_RAINING, 0.0F));
            this.packetInserter.insertPacketNext(new GameEventPacket(0, 0, GameEventPacket.GameEventType.CHANGE_RAIN_LEVEL, this.rainLevel));
            this.packetInserter.insertPacketNext(new GameEventPacket(0, 0, GameEventPacket.GameEventType.CHANGE_THUNDER_LEVEL, this.thunderLevel));
        }
    }

    // Delete all weather related game event packets
    @PacketHandler
    public void onGameEventPacket(GameEventPacket gameEventPacket) {
        GameEventPacket.GameEventType event = gameEventPacket.getEventType();
        switch (event) {
            case BEGIN_RAINING, CHANGE_THUNDER_LEVEL, END_RAINING, CHANGE_RAIN_LEVEL ->
                    gameEventPacket.setWriteCanceled(true);

            default -> {
                // Do nothing.
            }
        }
    }

    // Remove lighting strikes
    @PacketHandler(priority = PacketPriority.HIGHEST, ignoreCancelled = false)
    public void onSpawnEntityPacket(SpawnEntityPacket packet) {
        if (this.removeLightningStrikes) {
            if (packet.getEntityType() == EntityType.LIGHTNING_BOLT) {
                this.lightningStrikeEntityIDs.add(packet.getEntityID());
                packet.setWriteCanceled(true);
            }
        }
    }

    // Lightning strike entities that have already been removed don't need to be removed by the client.
    @PacketHandler(priority = PacketPriority.MONITOR, ignoreCancelled = true)
    public void onRemoveEntitiesPacket(RemoveEntitiesPacket packet) {
        IntArrayList entityIDs = packet.getEntityIDs();
        for (int i = 0; i < entityIDs.size(); i++) {
            // If a tracked entity id is present it will be removed from the array of entity ids.
            this.lightningStrikeEntityIDs.removeValue(entityIDs.get(i));
        }
    }

}
