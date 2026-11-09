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
import com.experimentalidea.replaypacketcleaner.packet.*;
import com.experimentalidea.replaypacketcleaner.packet.listener.*;
import com.experimentalidea.replaypacketcleaner.protocol.EntityType;

/// Remove all entities, except players.
public class EntityRemover implements PacketListener {

    public EntityRemover() {
        this.exemptEntities = new IntArrayList(8);
    }

    private final IntArrayList exemptEntities;


    // Track player entities ids and remove spawn packets for anything that is not a player.
    @PacketHandler(ignoreCancelled = true)
    public void onSpawnEntityPacket(SpawnEntityPacket spawnEntityPacket) {
        if (spawnEntityPacket.getEntityType() == EntityType.PLAYER) {
            this.exemptEntities.add(spawnEntityPacket.getEntityID());
        } else {
            spawnEntityPacket.setWriteCanceled(true);
        }
    }

    // Stop tracking a player's entity id when they are removed.
    @PacketHandler
    public void onRemoveEntitiesPacket(RemoveEntitiesPacket removeEntitiesPacket) {
        IntArrayList entityIDs = removeEntitiesPacket.getEntityIDs();
        for (int i = entityIDs.size() - 1; i >= 0; i--) {
            if (!this.exemptEntities.removeValue(entityIDs.get(i))) {
                entityIDs.remove(i);
            }
        }
        removeEntitiesPacket.setWriteCanceled(entityIDs.isEmpty());
    }


    // If a packet involves an entity that is getting removed, cancel writing out all the associated packets for that entity.
    @PacketHandler(priority = PacketPriority.LOW, ignoreCancelled = true)
    public void onLinkEntitiesPacket(LinkEntitiesPacket packet) {
        if (!this.exemptEntities.contains(packet.getHoldingEntityID()) && !this.exemptEntities.contains(packet.getAttachedEntityID())) {
            packet.setWriteCanceled(true);
        }
    }

    @PacketHandler(priority = PacketPriority.LOW, ignoreCancelled = true)
    public void onSetPassengersPacket(SetPassengersPacket packet) {
        if (!this.exemptEntities.contains(packet.getEntityID())) {
            packet.setWriteCanceled(true);
            return;
        }
        IntArrayList passengers = packet.getPassengerEntityIDs();
        for (int i = passengers.size() - 1; i >= 0; i--) {
            if (!this.exemptEntities.contains(passengers.get(i))) {
                passengers.remove(i);
            }
        }
    }

    @PacketHandler(priority = PacketPriority.NORMAL, ignoreCancelled = true)
    public void onEntityPacket(EntityPacket packet) {
        if (!this.exemptEntities.contains(packet.getEntityID())) {
            packet.setWriteCanceled(true);
        }
    }

}
