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
import com.experimentalidea.replaypacketcleaner.packet.LinkEntitiesPacket;
import com.experimentalidea.replaypacketcleaner.packet.Packet;
import com.experimentalidea.replaypacketcleaner.packet.SetPassengersPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

public interface LinkEntitiesPacketProcessor extends PacketProcessor {


    public static LinkEntitiesPacketProcessor create(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_8_9) {
            return new LinkEntities_Protocol_4();
        }
        return new LinkEntities_Protocol_107();
    }


    /**
     * For protocol versions 4 - 47 (1.7.2 - 1.8.9)
     * <p>
     * Link Entities Packet Data:
     * <br>Field 0: Entity ID - Int
     * <br>Field 1: Vehicle ID - Int
     * <br>Field 2: Leash - Boolean
     */
    public static class LinkEntities_Protocol_4 extends DynamicPacketProcessor<LinkEntitiesPacket, SetPassengersPacket> implements LinkEntitiesPacketProcessor {

        private LinkEntities_Protocol_4() {
            super(new LinkEntitiesPacket(), new SetPassengersPacket());
        }

        @Override
        public Packet deserialize(PacketReadBuffer buffer, LinkEntitiesPacket linkEntitiesPacket, SetPassengersPacket setPassengersPacket) {
            int entityID = buffer.getInt();
            int vehicleID = buffer.getInt();
            boolean leash = buffer.getBoolean();

            // Continue to use link entities packet object when being used to leash/unleash an entity.
            if (leash) {
                linkEntitiesPacket.setHoldingEntityID(vehicleID);
                linkEntitiesPacket.setAttachedEntityID(entityID);

                return linkEntitiesPacket;
            }

            // Else use set passengers packet object when setting an entity to riding another entity.
            setPassengersPacket.setEntityID(entityID);

            IntArrayList passenger = setPassengersPacket.getPassengerEntityIDs();
            passenger.clear();
            if (vehicleID != -1) {
                passenger.add(vehicleID);
            }

            return setPassengersPacket;
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, LinkEntitiesPacket linkEntitiesPacket, SetPassengersPacket setPassengersPacket) {
            if (linkEntitiesPacket != null) {
                buffer.putInt(linkEntitiesPacket.getAttachedEntityID());      // Entity ID
                buffer.putInt(linkEntitiesPacket.getHoldingEntityID());       // Vehicle ID
                buffer.putBoolean(true);                                 // Leash (true)
            } else {
                buffer.putInt(setPassengersPacket.getEntityID());             // Entity ID
                IntArrayList passenger = setPassengersPacket.getPassengerEntityIDs();
                buffer.putInt((passenger.isEmpty()) ? -1 : passenger.get(0));   // Vehicle ID
                buffer.putBoolean(false);                                // Leash (false)
            }
        }

    }


    /**
     * For protocol versions 107+ (1.9+)
     * <p>
     * Link Entities Packet Data:
     * <br>Field 0: Attached Entity ID - Int
     * <br>Field 1: Holding Entity ID - Int
     */
    public static class LinkEntities_Protocol_107 extends MonoPacketProcessor<LinkEntitiesPacket> implements LinkEntitiesPacketProcessor {

        private LinkEntities_Protocol_107() {
            super(new LinkEntitiesPacket());
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, LinkEntitiesPacket packet) {
            packet.setAttachedEntityID(buffer.getInt());
            packet.setHoldingEntityID(buffer.getInt());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, LinkEntitiesPacket packet) {
            buffer.putInt(packet.getAttachedEntityID());
            buffer.putInt(packet.getHoldingEntityID());
        }
    }

}
