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

/// A representation of a Link Entity Packet.
public class LinkEntitiesPacket extends EntityPacket {

    public LinkEntitiesPacket(long packetIndex, int timestamp, int attachedEntityID, int holdingEntityID) {
        super(packetIndex, timestamp, PacketType.Play.LINK_ENTITIES, holdingEntityID, false);
        this.attachedEntityID = attachedEntityID;
    }

    public LinkEntitiesPacket() {
        this(-1, -1, -1, -1);
    }

    private int attachedEntityID;


    /// Get the id of the entity holding the lead.
    public int getAttachedEntityID() {
        return this.attachedEntityID;
    }

    /// Set the id of the entity holding the lead.
    public void setAttachedEntityID(int attachedEntityID) {
        this.attachedEntityID = attachedEntityID;
    }

    /// Get the id of the entity being leashed by the attached entity. A value of -1 is for detaching a previously leashed holding entity.
    /// Returns the same value as getEntityID
    public int getHoldingEntityID() {
        return this.getEntityID();
    }

    /// Set the id of the entity being leashed by the attached entity. A value of -1 is for detaching a previously leashed holding entity.
    /// Same as setEntityID(...)
    public void setHoldingEntityID(int holdingEntityID) {
        this.setEntityID(holdingEntityID);
    }


    @Override
    public String toString() {
        return "LinkEntitiesPacket{" + super.toString() +
                ", attachedEntityID=" + this.attachedEntityID +
                "}";
    }

}
