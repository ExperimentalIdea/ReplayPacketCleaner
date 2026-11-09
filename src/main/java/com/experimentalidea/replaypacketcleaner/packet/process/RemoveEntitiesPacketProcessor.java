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
package com.experimentalidea.replaypacketcleaner.packet.process;

import com.experimentalidea.replaypacketcleaner.util.IntArrayList;
import com.experimentalidea.replaypacketcleaner.util.PacketReadBuffer;
import com.experimentalidea.replaypacketcleaner.util.PacketWriteBuffer;
import com.experimentalidea.replaypacketcleaner.packet.RemoveEntitiesPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

public abstract class RemoveEntitiesPacketProcessor extends MonoPacketProcessor<RemoveEntitiesPacket> {

    private RemoveEntitiesPacketProcessor() {
        super(new RemoveEntitiesPacket());
    }

    public static RemoveEntitiesPacketProcessor create(int protocolVersion) {
        if (protocolVersion == Version.MC_1_17_0) {
            return new RemoveEntities_Protocol_755_Only();
        }
        return new RemoveEntities_Protocol_4();
    }

    @Override
    public boolean isValid(RemoveEntitiesPacket packet) {
        return !packet.getEntityIDs().isEmpty();
    }

    /**
     * For protocol versions 4 - 754 & 776+ (1.7.2 - 1.16.5 & 1.17.1+)
     * <p>
     * Remove Entities Packet Data:
     * <br>Field 0: Prefixed Array (VarInt)
     * <br>- Entity ID - VarInt
     */
    private static class RemoveEntities_Protocol_4 extends RemoveEntitiesPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, RemoveEntitiesPacket packet) {
            IntArrayList entityIDs = packet.getEntityIDs();
            entityIDs.clear();
            int length = buffer.getVarInt();
            for (int i = 0; i < length; i++) {
                entityIDs.add(buffer.getVarInt());
            }
            packet.setEntityIDs(entityIDs);
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, RemoveEntitiesPacket packet) {
            IntArrayList entityIDs = packet.getEntityIDs();
            int length = entityIDs.size();
            buffer.putVarInt(length);
            for (int i = 0; i < length; i++) {
                buffer.putVarInt(entityIDs.get(i));
            }
        }
    }

    /**
     * For protocol version 755 (1.17) ONLY
     * <p>
     * Remove Entities Packet Data:
     * <br>Field 0: Entity ID - VarInt
     */
    private static class RemoveEntities_Protocol_755_Only extends RemoveEntitiesPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, RemoveEntitiesPacket packet) {
            IntArrayList entityIDs = packet.getEntityIDs();
            entityIDs.clear();
            entityIDs.add(buffer.getVarInt());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, RemoveEntitiesPacket packet) {
            buffer.putVarInt(packet.getEntityIDs().get(0));
            // If there's more than one entry, it will be handled and written out externally by the caller of processPacket(...)
        }
    }


}
