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
import com.experimentalidea.replaypacketcleaner.util.NonNullArrayList;

import java.util.Arrays;

/// Remove entities base on a list of entity types that should be kept or destroyed.
public class EntityRemover implements PacketListener {

    public EntityRemover(Action action, NonNullArrayList<EntityType> entityTypes) {
        this.exemptEntities = new IntArrayList(256);

        this.isExempt = new boolean[EntityType.values().length];
        if (action == Action.DESTROY) {
            Arrays.fill(this.isExempt, true);
        }

        for (int i = 0; i < entityTypes.size(); i++) {
            this.isExempt[entityTypes.get(i).ordinal()] = (action == Action.KEEP);
        }
    }

    /// Holds a list of entity ids that are exempt from being destroyed for the lifetime of the entity. TODO: Replace with something else for better performance?
    private final IntArrayList exemptEntities;

    /// This array is indexed into using the entity type ordinal value to get if that type of entity is exempt from being destroyed.
    private final boolean[] isExempt;


    // Track entities ids and remove spawn packets for anything that is not exempt.
    @PacketHandler(ignoreCancelled = true)
    public void onSpawnEntityPacket(SpawnEntityPacket packet) {
        if (this.isExempt[packet.getEntityType().ordinal()]) {
            this.exemptEntities.add(packet.getEntityID());
        } else {
            packet.setWriteCanceled(true);
        }
    }

    // Stop tracking of an entity id when it is removed.
    @PacketHandler
    public void onRemoveEntitiesPacket(RemoveEntitiesPacket packet) {
        IntArrayList entityIDs = packet.getEntityIDs();
        for (int i = entityIDs.size() - 1; i >= 0; i--) {
            if (!this.exemptEntities.removeValue(entityIDs.get(i))) {
                entityIDs.remove(i);
            }
        }
        packet.setWriteCanceled(entityIDs.isEmpty());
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


    public enum Action {
        NONE,
        KEEP,
        DESTROY,
    }

}
