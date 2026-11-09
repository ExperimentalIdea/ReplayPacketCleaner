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
import com.experimentalidea.replaypacketcleaner.packet.UpdateTimePacket;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

import java.util.List;

public abstract class UpdateTimePacketProcessor extends MonoPacketProcessor<UpdateTimePacket> {

    private UpdateTimePacketProcessor() {
        super(new UpdateTimePacket());
    }

    public static UpdateTimePacketProcessor create(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_21_1) {
            return new UpdateTime_Protocol_4();
        }
        if (protocolVersion <= Version.MC_1_21_11) {
            return new UpdateTime_Protocol_768();
        }
        return new UpdateTime_Protocol_775();
    }


    /**
     * For protocol versions 4 (1.7.2) to 774 (1.21.1)
     * <p>
     * Update Time Packet Data:
     * <br>Field 0: World Age - Long
     * <br>Field 1: Time - Long (Negative value indicates time is frozen)
     */
    private static class UpdateTime_Protocol_4 extends UpdateTimePacketProcessor {

        @Override
        public boolean isValid(UpdateTimePacket packet) {
            return !packet.getClocks().isEmpty();
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, UpdateTimePacket packet) {
            packet.setWorldAge(buffer.getLong());

            List<UpdateTimePacket.Clock> clocks = packet.getClocks();

            UpdateTimePacket.Clock clock = clocks.isEmpty() ? new UpdateTimePacket.Clock() : clocks.getFirst();
            if (clocks.size() != 1) {
                clocks.clear();
                clocks.add(clock);
            }

            clock.setID(UpdateTimePacket.Clock.DEFAULT_CLOCK_ID);
            long time = buffer.getLong();
            clock.setTime(time < 0 ? -time : time);
            clock.setFractionalTime(UpdateTimePacket.Clock.DEFAULT_FRACTIONAL_TIME);
            clock.setTimeAdvancementRate(time < 0 ? 0.0F : UpdateTimePacket.Clock.DEFAULT_ADVANCEMENT_RATE);
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, UpdateTimePacket packet) {
            buffer.putLong(packet.getWorldAge());
            UpdateTimePacket.Clock clock = packet.getClocks().getFirst();
            long time = clock.getTime();
            buffer.putLong(clock.getTimeAdvancementRate() == 0.0F ? -time : time);
        }
    }

    /**
     * For protocol versions 768 (1.21.2) to 774 (1.21.11)
     * <p>
     * Update Time Packet Data:
     * <br>Field 0: World Age - Long
     * <br>Field 1: Time - Long
     * <br>Field 2: Time Advance - Boolean
     */
    private static class UpdateTime_Protocol_768 extends UpdateTimePacketProcessor {

        @Override
        public boolean isValid(UpdateTimePacket packet) {
            return !packet.getClocks().isEmpty();
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, UpdateTimePacket packet) {
            packet.setWorldAge(buffer.getLong());

            List<UpdateTimePacket.Clock> clocks = packet.getClocks();

            UpdateTimePacket.Clock clock = clocks.isEmpty() ? new UpdateTimePacket.Clock() : clocks.getFirst();
            if (clocks.size() != 1) {
                clocks.clear();
                clocks.add(clock);
            }

            clock.setID(UpdateTimePacket.Clock.DEFAULT_CLOCK_ID);
            clock.setTime(buffer.getLong());
            clock.setFractionalTime(UpdateTimePacket.Clock.DEFAULT_FRACTIONAL_TIME);
            clock.setTimeAdvancementRate(buffer.getBoolean() ? UpdateTimePacket.Clock.DEFAULT_ADVANCEMENT_RATE : 0.0F);
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, UpdateTimePacket packet) {
            buffer.putLong(packet.getWorldAge());
            UpdateTimePacket.Clock clock = packet.getClocks().getFirst();
            buffer.putLong(clock.getTime());
            buffer.putBoolean(clock.getTimeAdvancementRate() != 0.0F);
        }
    }


    /**
     * For protocol versions 775+ (26.1+)
     * <p>
     * Update Time Packet Data:
     * <br>Field 0: World Age - Long
     * <br>Field 1: Clocks - Prefixed Array (VarInt)
     * <br>- Clock ID - VarInt
     * <br>- Time - VarLong
     * <br>- Fractional Time - Float
     * <br>- Advancement Rate - Float
     */
    private static class UpdateTime_Protocol_775 extends UpdateTimePacketProcessor {

        @Override
        public void deserialize(PacketReadBuffer buffer, UpdateTimePacket packet) {
            packet.setWorldAge(buffer.getLong());

            int length = buffer.getVarInt();

            // Try to reuse the existing array to avoid new allocations.
            // If the existing array is too large or small, a new one will have to be created.
            // We do not store extra clock objects as Packet Handlers are not supposed to contain any state.
            List<UpdateTimePacket.Clock> clocks = packet.getClocks();
            while (clocks.size() > length) {
                clocks.removeLast();
            }
            while (clocks.size() < length) {
                clocks.add(new UpdateTimePacket.Clock());
            }

            // Read in clock data.
            for (int i = 0; i < clocks.size(); i++) {
                UpdateTimePacket.Clock clock = clocks.get(i);
                clock.setID(buffer.getVarInt());
                clock.setTime(buffer.getVarLong());
                clock.setFractionalTime(buffer.getFloat());
                clock.setTimeAdvancementRate(buffer.getFloat());
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, UpdateTimePacket packet) {
            buffer.putLong(packet.getWorldAge());

            List<UpdateTimePacket.Clock> clocks = packet.getClocks();

            buffer.putVarInt(clocks.size());

            for (int i = 0; i < clocks.size(); i++) {
                UpdateTimePacket.Clock clock = clocks.get(i);
                buffer.putVarInt(clock.getID());
                buffer.putVarLong(clock.getTime());
                buffer.putFloat(clock.getFractionalTime());
                buffer.putFloat(clock.getTimeAdvancementRate());
            }
        }
    }


}
