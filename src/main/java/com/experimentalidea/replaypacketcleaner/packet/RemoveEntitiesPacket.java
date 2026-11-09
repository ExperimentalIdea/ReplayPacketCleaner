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
package com.experimentalidea.replaypacketcleaner.packet;

import com.experimentalidea.replaypacketcleaner.util.IntArrayList;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.util.Arrays;

/// A representation of a Remove Entities Packet.
public class RemoveEntitiesPacket extends Packet {

    public RemoveEntitiesPacket(long packetIndex, int timestamp, int[] entityIDs) {
        super(packetIndex, timestamp, PacketType.Play.REMOVE_ENTITIES, false);
        this.entityIDsList = new IntArrayList(8);
        this.entityIDsList.addAll(entityIDs);
    }

    public RemoveEntitiesPacket() {
        this(-1, -1, new int[0]);
    }

    private IntArrayList entityIDsList;


    ///  Returns the underlying int[] of entity ids
    public IntArrayList getEntityIDs() {
        return this.entityIDsList;
    }

    ///  Replace the underlying IntArrayList of entity ids with a new one. Provided IntArrayList must not be null.
    public void setEntityIDs(IntArrayList entityIDs) {
        if (entityIDs == null) {
            throw new IllegalArgumentException("InArrayList of entityIDs cannot be null");
        }
        this.entityIDsList = entityIDs;
    }


    @Override
    public String toString() {
        return "RemoveEntitiesPacket{" + super.toString() +
                ", entityIDsList=" + Arrays.toString(this.entityIDsList.toArray()) +
                "}";
    }

    @Override
    public RemoveEntitiesPacket clone() {
        RemoveEntitiesPacket removeEntitiesPacket = (RemoveEntitiesPacket) super.clone();
        removeEntitiesPacket.entityIDsList = this.entityIDsList.clone();
        return removeEntitiesPacket;
    }
}
