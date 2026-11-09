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
import com.experimentalidea.replaypacketcleaner.packet.Position;
import com.experimentalidea.replaypacketcleaner.packet.WorldEventPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

public abstract class WorldEventPacketProcessor extends MonoPacketProcessor<WorldEventPacket> {

    private WorldEventPacketProcessor() {
        super(new WorldEventPacket());
    }

    public static WorldEventPacketProcessor create(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_7_10) {
            return new WorldEvent_Protocol_4();
        }
        return new WorldEvent_Protocol_47(protocolVersion >= Version.MC_1_14_0 ? Position.Encoding.XZY : Position.Encoding.XYZ);
    }


    /**
     * For protocol versions 4 - 5 (1.7.2 - 1.7.10)
     * <p>
     * World Event Packet Data:
     * <br>Field 0: Event ID - Int
     * <br>Field 1: X - Int
     * <br>Field 2: Y - Byte (Assumed Unsigned because world height is 255 and a signed byte would max out at 127 - Wiki doesn't state)
     * <br>Field 3: Z - Int
     * <br>Field 4: Data - Int
     * <br>Field 5: Disable Relative Volume - Boolean
     */
    private static class WorldEvent_Protocol_4 extends WorldEventPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, WorldEventPacket packet) {
            packet.setEventID(buffer.getInt());
            packet.setPositionX(buffer.getInt());
            packet.setPositionY(buffer.getUnsignedByte());
            packet.setPositionZ(buffer.getInt());
            packet.setData(buffer.getInt());
            packet.setRelativeVolumeDisabled(buffer.getBoolean());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, WorldEventPacket packet) {
            buffer.putInt(packet.getEventID());
            buffer.putInt(packet.getPositionX());
            buffer.putUnsignedByte(Math.clamp(packet.getPositionY(), 0, 255));
            buffer.putInt(packet.getPositionZ());
            buffer.putInt(packet.getData());
            buffer.putBoolean(packet.isRelativeVolumeDisabled());
        }
    }

    /**
     * For protocol versions 47+ (1.8+)
     * <p>
     * World Event Packet Data:
     * <br>Field 0: Event ID - Int
     * <br>Field 1: Location - Position (encoded in 8 bytes)
     * <br>Field 2: Data - Int
     * <br>Field 3: Disable Relative Volume - Boolean
     */
    private static class WorldEvent_Protocol_47 extends WorldEventPacketProcessor {

        private WorldEvent_Protocol_47(Position.Encoding positionEncoding) {
            this.positionEncoding = positionEncoding;
        }

        private final Position.Encoding positionEncoding;


        @Override
        public void deserialize(PacketReadBuffer buffer, WorldEventPacket packet) {
            packet.setEventID(buffer.getInt());
            buffer.getPosition(this.positionEncoding, packet);
            packet.setData(buffer.getInt());
            packet.setRelativeVolumeDisabled(buffer.getBoolean());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, WorldEventPacket packet) {
            buffer.putInt(packet.getEventID());
            buffer.putPosition(packet, this.positionEncoding);
            buffer.putInt(packet.getData());
            buffer.putBoolean(packet.isRelativeVolumeDisabled());
        }
    }

}
