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

import com.experimentalidea.replaypacketcleaner.packet.*;
import com.experimentalidea.replaypacketcleaner.packet.listener.*;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

/// Removes most sound effects
public class SoundRemover implements PacketListener {

    public SoundRemover() {

    }

    @PacketHandler(ignoreCancelled = true, limit = {PacketType.Play.SOUND_EFFECT, PacketType.Play.CUSTOM_SOUND_EFFECT, PacketType.Play.ENTITY_SOUND_EFFECT})
    public void onSoundEffectPacket(UnimplementedPacket packet) {
        packet.setWriteCanceled(true);
    }


    @PacketHandler(ignoreCancelled = true)
    public void onGameEventPacket(GameEventPacket packet) {
        GameEventPacket.GameEventType eventType = packet.getEventType();
        if (eventType == GameEventPacket.GameEventType.PLAY_PUFFERFISH_STING_SOUND || eventType == GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE) {
            packet.setWriteCanceled(true);
        }
    }

    @PacketHandler(ignoreCancelled = true)
    public void onWorldEventPacket(WorldEventPacket packet) {
        if (packet.getEventID() < 1500) { // Appears values 3000+ may be particle & sound? Will have to look into that later...
            packet.setWriteCanceled(true);
        }
    }

}
