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
package com.experimentalidea.replaypacketcleaner.job.listener;

import com.experimentalidea.replaypacketcleaner.packet.Packet;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketHandler;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketListener;

/// Used for testing to force all the packet processors to deserialize packet data and handle listeners.
public class TestListener implements PacketListener {

    @PacketHandler
    public void onPacket(Packet packet) {
        // Do nothing.
    }
}
