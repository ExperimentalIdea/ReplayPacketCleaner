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
import com.experimentalidea.replaypacketcleaner.packet.GameEventPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

import java.util.Arrays;

public abstract class GameEventPacketProcessor extends MonoPacketProcessor<GameEventPacket> {

    private GameEventPacketProcessor() {
        super(new GameEventPacket());
    }

    public static GameEventPacketProcessor create(int protocolVersion) {

        // Protocol versions 4 - 5 (1.7.2 - 1.7.10)
        if (protocolVersion <= Version.MC_1_7_10) {
            return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                    GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                    GameEventPacket.GameEventType.END_RAINING,                     // 1
                    GameEventPacket.GameEventType.BEGIN_RAINING,                   // 2
                    GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                    GameEventPacket.GameEventType.WIN_GAME,                        // 4
                    GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                    GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                    GameEventPacket.GameEventType.FADE_VALUE,                      // 7
                    GameEventPacket.GameEventType.FADE_TIME,                       // 8
            });
        }

        // Protocol versions 47 - 340 (1.8 - 1.12.2)
        if (protocolVersion <= Version.MC_1_12_2) {
            return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                    GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                    GameEventPacket.GameEventType.END_RAINING,                     // 1
                    GameEventPacket.GameEventType.BEGIN_RAINING,                   // 2
                    GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                    GameEventPacket.GameEventType.WIN_GAME,                        // 4
                    GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                    GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                    GameEventPacket.GameEventType.FADE_VALUE,                      // 7
                    GameEventPacket.GameEventType.FADE_TIME,                       // 8
                    GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE,  // 10
            });
        }

        // Protocol versions 393 - 404 (1.13 - 1.13.2)
        if (protocolVersion <= Version.MC_1_13_2) {
            return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                    GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                    GameEventPacket.GameEventType.END_RAINING,                     // 1
                    GameEventPacket.GameEventType.BEGIN_RAINING,                   // 2
                    GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                    GameEventPacket.GameEventType.WIN_GAME,                        // 4
                    GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                    GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                    GameEventPacket.GameEventType.FADE_VALUE,                      // 7
                    GameEventPacket.GameEventType.FADE_TIME,                       // 8
                    GameEventPacket.GameEventType.PLAY_PUFFERFISH_STING_SOUND,     // 9
                    GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE,  // 10
            });
        }

        // Protocol versions 393 - 573 (1.13 - 1.15)
        if (protocolVersion <= Version.MC_1_15_0) {
            return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                    GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                    GameEventPacket.GameEventType.BEGIN_RAINING,                   // 1
                    GameEventPacket.GameEventType.END_RAINING,                     // 2
                    GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                    GameEventPacket.GameEventType.WIN_GAME,                        // 4
                    GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                    GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                    GameEventPacket.GameEventType.FADE_VALUE,                      // 7
                    GameEventPacket.GameEventType.FADE_TIME,                       // 8
                    GameEventPacket.GameEventType.PLAY_PUFFERFISH_STING_SOUND,     // 9
                    GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE,  // 10
            });
        }

        // Protocol versions 573 - 763 (1.15 - 1.20.1)
        if (protocolVersion <= Version.MC_1_20_1) {
            return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                    GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                    GameEventPacket.GameEventType.BEGIN_RAINING,                   // 1
                    GameEventPacket.GameEventType.END_RAINING,                     // 2
                    GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                    GameEventPacket.GameEventType.WIN_GAME,                        // 4
                    GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                    GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                    GameEventPacket.GameEventType.CHANGE_RAIN_LEVEL,               // 7
                    GameEventPacket.GameEventType.CHANGE_THUNDER_LEVEL,            // 8
                    GameEventPacket.GameEventType.PLAY_PUFFERFISH_STING_SOUND,     // 9
                    GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE,  // 10
                    GameEventPacket.GameEventType.TOGGLE_RESPAWN_SCREEN,           // 11
            });
        }

        // Protocol version 764 1.20.2
        if (protocolVersion == Version.MC_1_20_2) {
            return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                    GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                    GameEventPacket.GameEventType.BEGIN_RAINING,                   // 1
                    GameEventPacket.GameEventType.END_RAINING,                     // 2
                    GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                    GameEventPacket.GameEventType.WIN_GAME,                        // 4
                    GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                    GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                    GameEventPacket.GameEventType.CHANGE_RAIN_LEVEL,               // 7
                    GameEventPacket.GameEventType.CHANGE_THUNDER_LEVEL,            // 8
                    GameEventPacket.GameEventType.PLAY_PUFFERFISH_STING_SOUND,     // 9
                    GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE,  // 10
                    GameEventPacket.GameEventType.TOGGLE_RESPAWN_SCREEN,           // 11
                    GameEventPacket.GameEventType.TOGGLE_LIMITED_CRAFTING,         // 12
            });
        }

        // Protocol versions 765+ 1.20.3+
        return new GameEvent_Protocol_4(new GameEventPacket.GameEventType[]{
                GameEventPacket.GameEventType.NO_RESPAWN_BLOCK_AVAILABLE,      // 0
                GameEventPacket.GameEventType.BEGIN_RAINING,                   // 1
                GameEventPacket.GameEventType.END_RAINING,                     // 2
                GameEventPacket.GameEventType.CHANGE_GAME_MODE,                // 3
                GameEventPacket.GameEventType.WIN_GAME,                        // 4
                GameEventPacket.GameEventType.DEMO_EVENT,                      // 5
                GameEventPacket.GameEventType.PLAY_ARROW_HIT_SOUND,            // 6
                GameEventPacket.GameEventType.CHANGE_RAIN_LEVEL,               // 7
                GameEventPacket.GameEventType.CHANGE_THUNDER_LEVEL,            // 8
                GameEventPacket.GameEventType.PLAY_PUFFERFISH_STING_SOUND,     // 9
                GameEventPacket.GameEventType.PLAY_ELDER_GUARDIAN_APPEARANCE,  // 10
                GameEventPacket.GameEventType.TOGGLE_RESPAWN_SCREEN,           // 11
                GameEventPacket.GameEventType.TOGGLE_LIMITED_CRAFTING,         // 12
                GameEventPacket.GameEventType.START_WAIT_FOR_LEVEL_CHUNKS      // 13
        });
    }


    /**
     * For protocol versions 4+ (1.7.2+)
     * <p>
     * Game Event Packet Data:
     * <br>Field 0: Event - Unsigned Byte
     * <br>Field 1: Value - Float
     */
    private static class GameEvent_Protocol_4 extends GameEventPacketProcessor {

        private GameEvent_Protocol_4(GameEventPacket.GameEventType[] supportedEventTypeMap) {
            this.idToEventType = supportedEventTypeMap;

            GameEventPacket.GameEventType[] allEventTypes = GameEventPacket.GameEventType.values();
            this.eventTypeToId = new int[allEventTypes.length];
            Arrays.fill(this.eventTypeToId, -1);
            for (int i = 0; i < supportedEventTypeMap.length; i++) {
                this.eventTypeToId[supportedEventTypeMap[i].ordinal()] = i;
            }
        }

        private final GameEventPacket.GameEventType[] idToEventType;
        private final int[] eventTypeToId;


        @Override
        public boolean isValid(GameEventPacket packet) {
            return this.eventTypeToId[packet.getEventType().ordinal()] != -1;
        }


        @Override
        public void deserialize(PacketReadBuffer buffer, GameEventPacket packet) {
            packet.setEventType(this.idToEventType[buffer.getUnsignedByte()]);
            packet.setValue(buffer.getFloat());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, GameEventPacket packet) {
            buffer.putUnsignedByte(this.eventTypeToId[packet.getEventType().ordinal()]);
            buffer.putFloat(packet.getValue());
        }
    }

}
