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
package com.experimentalidea.replaypacketcleaner.packet.listener;

import com.experimentalidea.replaypacketcleaner.packet.Packet;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.util.function.BiConsumer;

public class RegisteredPacketListener implements Comparable<RegisteredPacketListener> {

    public RegisteredPacketListener(PacketListener listenerInstance, BiConsumer<PacketListener, Packet> executor, PacketPriority priority, PacketType.Play[] limit, boolean ignoreCancelled) {
        this.listenerInstance = listenerInstance;
        this.executor = executor;
        this.limit = limit;
        this.priority = priority;
        this.ignoreCancelled = ignoreCancelled;
    }

    private final PacketListener listenerInstance;
    private final BiConsumer<PacketListener, Packet> executor;
    private final PacketPriority priority;
    private final PacketType.Play[] limit;
    private final boolean ignoreCancelled;


    public void execute(Packet packet) {
        if (packet.isWriteCanceled() && this.ignoreCancelled) {
            return;
        }

        // Some packet objects are used for multiple packet types.
        // In those cases there may be limit on which underlying types the packet listener should be invoked.
        if (this.limit.length > 0 && !this.limitContains(packet.getPacketType())) {
            return;
        }

        this.executor.accept(this.listenerInstance, packet);
    }

    private boolean limitContains(PacketType.Play packetType) {
        for (int i = 0; i < (this.limit.length - 1); i++) {
            if (this.limit[i] == packetType) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int compareTo(RegisteredPacketListener otherListener) {
        return this.priority.compareTo(otherListener.priority);
    }

}
