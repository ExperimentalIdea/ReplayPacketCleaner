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
package com.experimentalidea.replaypacketcleaner.packet;

import com.experimentalidea.replaypacketcleaner.util.NonNullArrayList;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/// A representation of an Update Time Packet.
public class UpdateTimePacket extends Packet {


    public UpdateTimePacket(long packetIndex, int timestamp, long worldAge, Clock... clocks) {
        super(packetIndex, timestamp, PacketType.Play.UPDATE_TIME, false);
        this.worldAge = worldAge;
        this.clocks = new NonNullArrayList<>(clocks.length + 1);
        this.clocks.addAll(Arrays.asList(clocks));
    }

    public UpdateTimePacket() {
        this(-1L, -1, -1L, new Clock());
    }

    private long worldAge;
    private List<Clock> clocks;


    public long getWorldAge() {
        return this.worldAge;
    }

    public void setWorldAge(long worldAge) {
        this.worldAge = Math.max(worldAge, 0);;
    }

    public List<Clock> getClocks() {
        return this.clocks;
    }


    @Override
    public String toString() {
        return "UpdateTimePacket{" + super.toString() +
                ", worldAge=" + this.worldAge +
                ", clocks=" + Arrays.toString(this.clocks.toArray()) +
                "}";
    }

    @Override
    public UpdateTimePacket clone() {
        UpdateTimePacket clone = (UpdateTimePacket) super.clone();
        List<Clock> clockClones = new ArrayList<>(this.clocks.size() + 1);
        for (Clock clock : this.clocks) {
            clockClones.add(clock.clone());
        }
        clone.clocks = clockClones;
        return clone;
    }


    public static class Clock implements Cloneable {

        public Clock(int id, long time, float fractionalTime, float advancementRate) {
            this.id = id;
            this.time = time;
            this.fractionalTime = fractionalTime;
            this.advancementRate = advancementRate;
        }

        public Clock() {
            this(DEFAULT_CLOCK_ID, DEFAULT_TIME, DEFAULT_FRACTIONAL_TIME, DEFAULT_ADVANCEMENT_RATE);
        }

        public static final int DEFAULT_CLOCK_ID = -1;
        public static final long DEFAULT_TIME = 0L;
        public static final float DEFAULT_FRACTIONAL_TIME = 0.0F;
        public static final float DEFAULT_ADVANCEMENT_RATE = 1.0F;

        private int id;
        private long time;
        private float fractionalTime;
        private float advancementRate;


        public int getID() {
            return this.id;
        }

        public void setID(int id) {
            this.id = id;
        }


        public long getTime() {
            return this.time;
        }

        public void setTime(long time) {
            this.time = Math.max(time, 0);
        }


        public float getFractionalTime() {
            return this.fractionalTime;
        }

        public void setFractionalTime(float fractionalTime) {
            this.fractionalTime = Math.max(fractionalTime, 0.0F);
        }


        public float getTimeAdvancementRate() {
            return this.advancementRate;
        }

        public void setTimeAdvancementRate(float advancementRate) {
            this.advancementRate = Math.max(advancementRate, 0.0F);
        }


        @Override
        public String toString() {
            return "Clock{" + super.toString() +
                    ", id=" + id +
                    ", time=" + this.time +
                    ", fractionalTime=" + this.fractionalTime +
                    ", advancementRate=" + this.advancementRate +
                    "}";
        }

        @Override
        public Clock clone() {
            try {
                return (Clock) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError();
            }
        }
    }

}
