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

/// A representation of a Pickup Item Packet.
public class PickupItemPacket extends EntityPacket {

    public PickupItemPacket(long packetIndex, int timestamp, int collectedEntityID, int collectorEntityID, int pickupItemCount) {
        super(packetIndex, timestamp, PacketType.Play.PICKUP_ITEM, collectorEntityID, false);
        this.collectedEntityID = collectedEntityID;
        this.pickupItemCount = pickupItemCount;
    }

    public PickupItemPacket() {
        this(-1, -1, -1, -1, -1);
    }

    private int collectedEntityID;
    private int pickupItemCount;


    /// Get the id of the entity being collected.
    public int getCollectedEntityID() {
        return this.collectedEntityID;
    }

    public void setCollectedEntityID(int collectedEntityID) {
        this.collectedEntityID = collectedEntityID;
    }

    /// Get the id of the entity collecting the item.
    /// Returns the same value as getEntityID
    public int getCollectorEntityID() {
        return this.getEntityID();
    }

    /// Set the id of the entity collecting the other entity.
    /// Same as setEntityID(...)
    public void setCollectorEntityID(int collectorEntityID) {
        this.setEntityID(collectorEntityID);
    }

    /// Get the number of items in the stack.
    public int getPickupItemCount() {
        return this.pickupItemCount;
    }

    public void setPickupItemCount(int count) {
        this.pickupItemCount = count;
    }


    @Override
    public String toString() {
        return "PickupItemPacket{" + super.toString() +
                ", collectedEntityID=" + this.collectedEntityID +
                ", pickupItemCount=" + this.pickupItemCount +
                "}";
    }

}
