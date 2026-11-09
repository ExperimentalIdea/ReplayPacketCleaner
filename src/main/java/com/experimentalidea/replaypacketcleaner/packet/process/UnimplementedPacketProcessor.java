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
import com.experimentalidea.replaypacketcleaner.packet.UnimplementedPacket;

public class UnimplementedPacketProcessor extends MonoPacketProcessor<UnimplementedPacket> {

    private UnimplementedPacketProcessor() {
        super(new UnimplementedPacket());
    }

    public static UnimplementedPacketProcessor create() {
        return new UnimplementedPacketProcessor();
    }


    @Override
    public void deserialize(PacketReadBuffer buffer, UnimplementedPacket packet) {
        // Nothing to implement. Unimplemented packet.
    }

    @Override
    public void serialize(PacketWriteBuffer buffer, UnimplementedPacket packet) {
        // Nothing to implement. Read only.
    }


}
