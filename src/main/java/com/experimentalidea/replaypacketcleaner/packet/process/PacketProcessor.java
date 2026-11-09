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

import com.experimentalidea.replaypacketcleaner.util.PacketByteBuffer;
import com.experimentalidea.replaypacketcleaner.packet.Packet;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketListener;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

public interface PacketProcessor {

    public Packet processPacket(long packetIndex, int timestamp, PacketType.Play packetType, PacketByteBuffer buffer);

    public void serializePacket(Packet packet, PacketByteBuffer buffer);

    public boolean isPacketValid(Packet packet);

    public void registerListeners(PacketListener... listeners);

    public int listenersRegistered();

}
