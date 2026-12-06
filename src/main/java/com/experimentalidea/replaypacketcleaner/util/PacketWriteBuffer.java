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

/**
 * An interface typically used for passing around a {@link PacketByteBuffer} that should only be written to.
 * */
public interface PacketWriteBuffer {

    /**
     * Returns the current position of this buffer.
     *
     * @return The position.
     * @see java.nio.ByteBuffer
     */
    public int position();


    /**
     * Puts a boolean value into this buffer.
     *
     * @param value The boolean value.
     */
    public void putBoolean(boolean value);

    /**
     * Puts an unsigned byte value into this buffer.
     *
     * @param value The unsigned byte value.
     */
    public void putUnsignedByte(int value);

    /**
     * Puts a signed byte value into this buffer.
     *
     * @param value The signed byte value.
     */
    public void putByte(byte value);

    /**
     * Puts a short value into this buffer encoded in two bytes.
     *
     * @param value The short value.
     */
    public void putShort(short value);

    /**
     * Puts an int value into this buffer encoded in four bytes.
     *
     * @param value The int value.
     */
    public void putInt(int value);

    /**
     * Puts an int value into this buffer encoded as a VarInt.
     * The number of bytes written varies depending on the size of the number.
     *
     * @param value The int value.
     */
    public void putVarInt(int value);

    /**
     * Puts a long value into this buffer encoded in eight bytes.
     *
     * @param value The long value.
     */
    public void putLong(long value);

    /**
     * Puts a long value into this buffer encoded as a VarLong.
     * The number of bytes written varies depending on the size of the number.
     *
     * @param value The long value.
     */
    public void putVarLong(long value);

    /**
     * Puts a float value into this buffer encoded in four bytes.
     *
     * @param value The float value.
     */
    public void putFloat(float value);

    /**
     * Puts a double value into this buffer encoded in eight bytes.
     *
     * @param value The double value.
     */
    public void putDouble(double value);

    /**
     * Puts a prefixed length UTF-8 string into this buffer.
     * The length of the string is prefixed by a VarInt. The maximum valid length is 32,767 bytes.
     *
     * @param string The string value.
     * @throws StringLengthException If the string decodes into greater than 32,767 bytes.
     */
    public void putString(String string) throws StringLengthException;


    /**
     * Puts eight bytes in this buffer as a position value.
     * A {@link Position} is a set of three integer values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a block location within the world packed into one 8 bit long value.
     * 26 bits are used to encode the <code>x</code> and <code>z</code> coordinates while 12 bits are used to encode the <code>y</code> value.
     * The order these values are encoded in is dependent on the protocol.
     *
     * @param source           The position to encode into this buffer from.
     * @param positionEncoding The order the position is encoded in.
     * @throws NullPointerException If the provided positionEncoding is null.
     */
    public void putPosition(Position source, Position.Encoding positionEncoding);

    /**
     * Puts 24 bytes in this buffer as a location value.
     * A {@link Location} is a set of three floating point values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a location within the world.
     * Equivalent of using <code>putDouble()</code> 3 times in a row to put the xyz values.
     * This method exists to avoid having to handle each value individually.
     *
     * @param source The location to put the xyz values from into this buffer.
     */
    public void putLocation(Location source);

    /**
     * Puts 6 bytes in this buffer as a velocity value.
     * A {@link Velocity} is a set of three floating point values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a vector.
     * In protocol versions 772 (1.21.8) and prior, the velocity is encoded as 3 short values.
     * This method converts & puts those values from their double xyz values by multiplying them by 8000.0.
     * As such the maximum range of any xyz value is from <code>-4.096</code> to <code>4.095875</code>.
     * Any xyz values outside this range will clamp to the minium or maximum value respectively.
     * <p>
     * This is superseded by <code>putLpVec3()</code> for newer protocol versions.
     *
     * @param source The velocity to put the xyz values from into this buffer.
     * @see putLpVec3
     */
    public void putVelocity(Velocity source);

    /**
     * Puts (typically) 6 bytes in this buffer as a velocity value.
     * A {@link Velocity} is a set of three floating point values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a vector.
     * Used by protocol versions 773 (1.21.9) and onward.
     * <p>
     * The LpVec3 encoding supersedes <code>putVelocity()</code> for newer protocol versions.
     *
     * @param source The velocity to put the xyz values from into this buffer.
     * @see putVelocity
     * @see <a href="https://minecraft.wiki/w/Java_Edition_protocol/Data_types#LpVec3">Minecraft Wiki LpVec3 Encoding</a>
     */
    public void putLpVec3(Velocity source);


}
