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

import com.experimentalidea.replaypacketcleaner.util.IntArrayList;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.util.Arrays;

/// A representation of a Set Passengers Packet.
/// For 1.8 & 1.7 this packet object will be used to represent LINK ENTITIES type packets that are for setting an entity riding another (Leashing entities will still be handled by the Link Entities packet object in 1.8 & 1.7).
public class SetPassengersPacket extends EntityPacket {

    public SetPassengersPacket(long packetIndex, int timestamp, int entityID, int[] passengerEntityIDs) {
        super(packetIndex, timestamp, PacketType.Play.SET_PASSENGERS, entityID, false);
        this.passengerEntityIDs = new IntArrayList(8);
        this.passengerEntityIDs.addAll(passengerEntityIDs);
    }

    public SetPassengersPacket() {
        this(-1, -1, -1, new int[0]);
    }

    private IntArrayList passengerEntityIDs;


    ///  Returns the underlying int[] of entity ids
    public IntArrayList getPassengerEntityIDs() {
        return this.passengerEntityIDs;
    }

    ///  Replace the underlying int[] of passenger entity ids with a new one. Provided int[] must not be null.
    public void setPassengerIDs(IntArrayList passengerEntityIDs) {
        if (passengerEntityIDs == null) {
            throw new IllegalArgumentException("IntArrayList of passengerEntityIDs cannot be null");
        }
        this.passengerEntityIDs = passengerEntityIDs;
    }


    @Override
    public String toString() {
        return "SetPassengersPacket{" + super.toString() +
                ", passengerEntityIDs=" + Arrays.toString(this.passengerEntityIDs.toArray()) +
                "}";
    }

    @Override
    public SetPassengersPacket clone() {
        SetPassengersPacket setPassengersPacket = (SetPassengersPacket) super.clone();
        setPassengersPacket.passengerEntityIDs = this.passengerEntityIDs.clone();
        return setPassengersPacket;
    }

}
