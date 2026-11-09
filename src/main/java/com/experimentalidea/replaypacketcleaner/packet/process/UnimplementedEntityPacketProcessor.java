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
import com.experimentalidea.replaypacketcleaner.packet.UnimplementedEntityPacket;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

public class UnimplementedEntityPacketProcessor extends MonoPacketProcessor<UnimplementedEntityPacket> {

    private UnimplementedEntityPacketProcessor() {
        super(new UnimplementedEntityPacket());
    }

    public static UnimplementedEntityPacketProcessor create() {
        return new UnimplementedEntityPacketProcessor();
    }


    @Override
    public void deserialize(PacketReadBuffer buffer, UnimplementedEntityPacket packet) {
        // Currently all entity packet types that are covered by unimplemented entity packets begin with the entity ID (Typically as a VarInt, but in one case as aInt).
        if (packet.getPacketType() == PacketType.Play.ENTITY_EVENT) {
            packet.setEntityID(buffer.getInt());
        } else {
            packet.setEntityID(buffer.getVarInt());
        }
        // Rest of the packet data is ignored.
    }

    @Override
    public void serialize(PacketWriteBuffer buffer, UnimplementedEntityPacket packet) {
        // Nothing to implement. Read only.
    }


}
