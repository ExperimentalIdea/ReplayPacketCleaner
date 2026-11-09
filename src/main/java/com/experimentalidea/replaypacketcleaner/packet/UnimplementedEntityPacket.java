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

/// Used for entity packets that are not implemented by RPC. Only the entity ID is parsed and available for listeners to read.
public class UnimplementedEntityPacket extends EntityPacket {

    public UnimplementedEntityPacket(long packetIndex, int timestamp, PacketType.Play packetType, int entityID) {
        super(packetIndex, timestamp, packetType, entityID, true);
    }

    public UnimplementedEntityPacket() {
        this(-1, -1, PacketType.Play.UNDEFINED, -1);
    }


    // Nothing to implement. Entity ID is handled by EntityPacket.


    @Override
    public String toString() {
        return "UnimplementedEntityPacket{" + super.toString() + "}";
    }

}
