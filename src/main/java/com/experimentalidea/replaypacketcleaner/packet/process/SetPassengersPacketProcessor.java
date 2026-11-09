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
import com.experimentalidea.replaypacketcleaner.packet.SetPassengersPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

public abstract class SetPassengersPacketProcessor extends MonoPacketProcessor<SetPassengersPacket> {

    private SetPassengersPacketProcessor() {
        super(new SetPassengersPacket());
    }

    public static SetPassengersPacketProcessor create(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_8_9) {
            return new SetPassengers_Protocol_Unsupported();
        }
        return new SetPassengers_Protocol_107();
    }

    /**
     * Unsupported for protocol versions prior to 107 (1.9)
     * See {@link LinkEntitiesPacketProcessor} for 1.7 & 1.8.
     */
    private static class SetPassengers_Protocol_Unsupported extends SetPassengersPacketProcessor {

        @Override
        public boolean isValid(SetPassengersPacket passengersPacket) {
            return false;
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SetPassengersPacket packet) {
            throw new UnsupportedOperationException("Set Passengers Unsupported for this protocol version");
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SetPassengersPacket packet) {
            throw new UnsupportedOperationException("Set Passengers Unsupported for this protocol version");
        }
    }

    /**
     * For protocol versions 107+ (1.9+)
     * <p>
     * Update Time Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Passengers - Prefixed Array (VarInt)
     * <br>- Passenger Entity ID
     */
    private static class SetPassengers_Protocol_107 extends SetPassengersPacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, SetPassengersPacket packet) {
            packet.setEntityID(buffer.getVarInt());

            IntArrayList passengerEntityIDs = packet.getPassengerEntityIDs();
            passengerEntityIDs.clear();

            int length = buffer.getVarInt();
            for (int i = 0; i < length; i++) {
                passengerEntityIDs.add(buffer.getVarInt());
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SetPassengersPacket packet) {
            buffer.putVarInt(packet.getEntityID());

            IntArrayList passengerEntityIDs = packet.getPassengerEntityIDs();
            int length = passengerEntityIDs.size();
            buffer.putVarInt(length);

            for (int i = 0; i < length; i++) {
                buffer.putVarInt(passengerEntityIDs.get(i));
            }
        }
    }

}
