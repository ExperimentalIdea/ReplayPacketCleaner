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

import com.experimentalidea.replaypacketcleaner.util.PacketReadBuffer;
import com.experimentalidea.replaypacketcleaner.util.PacketWriteBuffer;
import com.experimentalidea.replaypacketcleaner.packet.PickupItemPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

public abstract class PickupItemPacketProcessor extends MonoPacketProcessor<PickupItemPacket> {

    private PickupItemPacketProcessor() {
        super(new PickupItemPacket());
    }

    public static PickupItemPacketProcessor create(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_7_10) {
            return new PickupItem_Protocol_4();
        }
        if (protocolVersion <= Version.MC_1_10_2) {
            return new PickupItem_Protocol_47();
        }
        return new PickupItem_Protocol_315();
    }


    /**
     * For protocol versions 4 - 5 (1.7.2 - 1.7.10)
     * <p>
     * Pickup Item Packet Data:
     * <br>Field 0: Collected Entity ID - Int
     * <br>Field 1: Collector Entity ID - Int
     */
    private static class PickupItem_Protocol_4 extends PickupItemPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, PickupItemPacket packet) {
            packet.setCollectedEntityID(buffer.getInt());
            packet.setCollectorEntityID(buffer.getInt());
            packet.setPickupItemCount(1);
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, PickupItemPacket packet) {
            buffer.putInt(packet.getCollectedEntityID());
            buffer.putInt(packet.getCollectorEntityID());
        }
    }

    /**
     * For protocol versions 47 - 210 (1.8 - 1.10.2)
     * <p>
     * Pickup Item Packet Data:
     * <br>Field 0: Collected Entity ID - VarInt
     * <br>Field 1: Collector Entity ID - VarInt
     */
    private static class PickupItem_Protocol_47 extends PickupItemPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, PickupItemPacket packet) {
            packet.setCollectedEntityID(buffer.getVarInt());
            packet.setCollectorEntityID(buffer.getVarInt());
            packet.setPickupItemCount(1);
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, PickupItemPacket packet) {
            buffer.putVarInt(packet.getCollectedEntityID());
            buffer.putVarInt(packet.getCollectorEntityID());
        }
    }

    /**
     * For protocol versions 315+ (1.11+)
     * <p>
     * Pickup Item Packet Data:
     * <br>Field 0: Collected Entity ID - VarInt
     * <br>Field 1: Collector Entity ID - VarInt
     * <br>Field 2: Pickup Item Count - VarInt
     */
    private static class PickupItem_Protocol_315 extends PickupItemPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, PickupItemPacket packet) {
            packet.setCollectedEntityID(buffer.getVarInt());
            packet.setCollectorEntityID(buffer.getVarInt());
            packet.setPickupItemCount(buffer.getVarInt());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, PickupItemPacket packet) {
            buffer.putVarInt(packet.getCollectedEntityID());
            buffer.putVarInt(packet.getCollectorEntityID());
            buffer.putVarInt(packet.getPickupItemCount());
        }
    }

}
