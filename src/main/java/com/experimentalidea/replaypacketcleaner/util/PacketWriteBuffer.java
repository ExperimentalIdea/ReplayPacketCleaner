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
package com.experimentalidea.replaypacketcleaner.util;

import com.experimentalidea.replaypacketcleaner.packet.Location;
import com.experimentalidea.replaypacketcleaner.packet.Position;
import com.experimentalidea.replaypacketcleaner.packet.Velocity;

public interface PacketWriteBuffer {


    public void putBoolean(boolean value);

    public void putUnsignedByte(int value);

    public void putByte(byte value);

    public void putShort(short value);

    public void putInt(int value);

    public void putVarInt(int value);

    public void putLong(long value);

    public void putVarLong(long value);

    public void putFloat(float value);

    public void putDouble(double value);

    public void putString(String string);


    public void putPosition(Position source, Position.Encoding positionEncoding);

    public void putLocation(Location source);

    public void putVelocity(Velocity source);

    public void putLpVec3(Velocity source);


}
