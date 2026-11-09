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

import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

/// The basis for all entity packets. (Except for Entity Sound Effect and Remove Entities packets which do not extend this class)
public abstract class EntityPacket extends Packet {


    public EntityPacket(long packetIndex, int timestamp, PacketType.Play packetType, int entityID, boolean readOnly) {
        super(packetIndex, timestamp, packetType, readOnly);
        this.entityID = entityID;
    }

    private int entityID;

    public int getEntityID() {
        return entityID;
    }

    public void setEntityID(int entityID) {
        this.entityID = entityID;
    }

    @Override
    public String toString() {
        return "EntityPacket{" + super.toString() +
                ", entityID=" + this.entityID + "}";
    }

}
