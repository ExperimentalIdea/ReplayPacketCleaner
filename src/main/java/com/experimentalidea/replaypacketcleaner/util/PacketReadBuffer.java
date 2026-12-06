package com.experimentalidea.replaypacketcleaner.util;

import com.experimentalidea.replaypacketcleaner.packet.Location;
import com.experimentalidea.replaypacketcleaner.packet.Position;
import com.experimentalidea.replaypacketcleaner.packet.Velocity;

/**
 * An interface typically used for passing around a {@link PacketByteBuffer} that should only be read from.
 * */
public interface PacketReadBuffer {

    /**
     * Rewinds this buffer back to the start.
     *
     * @see java.nio.ByteBuffer
     */
    public void rewind();

    /**
     * Returns the number of remaining bytes available to be read from this buffer.
     *
     * @return The number of bytes remaining.
     * @see java.nio.ByteBuffer
     */
    public int remaining();

    /**
     * Returns the current position of this buffer.
     *
     * @return The position.
     * @see java.nio.ByteBuffer
     */
    public int position();

    /**
     * Skips over the specified number of bytes in this buffer.
     *
     * @throws java.nio.BufferUnderflowException If the number of bytes to skip is greater than the number of remaining available bytes in this buffer.
     * @see java.nio.ByteBuffer
     */
    public void skip(int numberOfBytes);


    /**
     * Gets the next byte in this buffer as a boolean value.
     *
     * @return The next byte interpreted as a boolean value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least one byte remaining.
     */
    public boolean getBoolean();

    /**
     * Gets the next byte in this buffer as an unsigned byte value.
     *
     * @return The next byte interpreted as an unsigned byte value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least one byte remaining.
     */
    public int getUnsignedByte();

    /**
     * Gets the next byte in this buffer.
     *
     * @return The next byte interpreted as an unsigned byte value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least one byte remaining.
     */
    public byte getByte();

    /**
     * Gets the next two bytes in this buffer as a short value.
     *
     * @return The next two bytes interpreted as a short value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least two bytes remaining.
     */
    public short getShort();

    /**
     * Gets the next four bytes in this buffer as an int value.
     *
     * @return The next four bytes interpreted as an int value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least four bytes remaining.
     */
    public int getInt();

    /**
     * Gets and interprets the next 1-5 bytes in this buffer as an int value.
     * The number of bytes read varies depending on the size of the number.
     *
     * @return The next 1-5 bytes interpreted as an int value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have the required number of bytes remaining to decode this VarInt.
     * @throws VariableLengthNumberException     If the interpretation of the VarInt would exceed 5 bytes.
     */
    public int getVarInt() throws VariableLengthNumberException;

    /**
     * Gets the next eight bytes in this buffer as a long value.
     *
     * @return The next eight bytes interpreted as a long value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least eight bytes remaining.
     */
    public long getLong();

    /**
     * Gets and interprets the next 1-10 bytes in this buffer as a long value.
     * The number of bytes read varies depending on the size of the number.
     *
     * @return The next 1-10 bytes interpreted as a long value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have the required number of bytes remaining to decode this VarLong.
     * @throws VariableLengthNumberException     If the interpretation of the VarLong would exceed 10 bytes.
     */
    public long getVarLong();

    /**
     * Gets the next four bytes in this buffer as a float value.
     *
     * @return The next four bytes interpreted as a float value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least four bytes remaining.
     */
    public float getFloat();

    /**
     * Gets the next eight bytes in this buffer as a double value.
     *
     * @return The next eight bytes interpreted as a double value.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least eight bytes remaining.
     */
    public double getDouble();

    /**
     * Gets a prefixed length UTF-8 string from this buffer.
     * The length of the string is prefixed by a VarInt. The maximum valid length is
     *
     * @return The string value.
     * @throws VariableLengthNumberException     If the interpretation of the VarInt prefix would exceed 5 bytes.
     * @throws StringLengthException             If the VarInt prefix is negative or greater than 32,767.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have the required number of bytes remaining to decode this string.
     */
    public String getString() throws StringLengthException;


    /**
     * Gets the next eight bytes in this buffer as a position value.
     * A {@link Position} is a set of three integer values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a block location within the world packed into one 8 bit long value.
     * 26 bits are used to encode the <code>x</code> and <code>z</code> coordinates while 12 bits are used to encode the <code>y</code> value.
     * The order these values are encoded in is dependent on the protocol.
     *
     * @param positionEncoding The order the position is encoded in.
     * @param target           Updates the provided position with the decoded values. Or if null, a new position object will be allocated.
     * @return The provided position target with the set of position values updated. Or if target null, as a newly allocated position object is returned.
     * @throws NullPointerException              If the provided positionEncoding is null.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least eight bytes remaining.
     */
    public Position getPosition(Position.Encoding positionEncoding, Position target);

    /**
     * Gets the next 24 bytes in this buffer as a location value.
     * A {@link Location} is a set of three floating point values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a location within the world.
     * Equivalent of using <code>getDouble()</code> 3 times in a row to get the xyz values.
     * This method exists to avoid having to handle each value individually.
     *
     * @param target Updates the provided location with the values. Or if null, a new location object will be allocated.
     * @return The provided location target with the set of location values updated. Or if target null, as a newly allocated location object is returned.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least 24 bytes remaining.
     */
    public Location getLocation(Location target);

    /**
     * Gets the next 6 bytes in this buffer as a velocity value.
     * A {@link Velocity} is a set of three floating point values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a vector.
     * In protocol versions 772 (1.21.8) and prior, the velocity is encoded as 3 short values.
     * This method gets and converts those values to their double xyz values by dividing them by 8000.0.
     * As such the maximum range of any xyz value is from <code>-4.096</code> to <code>4.095875</code>.
     * <p>
     * This is superseded by <code>getLpVec3()</code> for newer protocol versions.
     *
     * @param target Updates the provided velocity with the values. Or if null, a new velocity object will be allocated.
     * @return The provided location target with the set of velocity values updated. Or if target null, as a newly allocated velocity object is returned.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least 24 bytes remaining.
     * @see getLpVec3
     */
    public Velocity getVelocity(Velocity target);

    /**
     * Gets and interprets the next (typically) 6 in this buffer as a velocity value.
     * A {@link Velocity} is a set of three floating point values (<code>x</code>, <code>y</code>, <code>z</code>) that represent a vector.
     * Used by protocol versions 773 (1.21.9) and onward.
     * <p>
     * The LpVec3 encoding supersedes <code>getVelocity()</code> for newer protocol versions.
     *
     * @param target Updates the provided velocity with the values. Or if null, a new velocity object will be allocated.
     * @return The provided location target with the set of velocity values updated. Or if target null, as a newly allocated velocity object is returned.
     * @throws java.nio.BufferUnderflowException If this buffer doesn't have at least 24 bytes remaining.
     * @see getVelocity
     * @see <a href="https://minecraft.wiki/w/Java_Edition_protocol/Data_types#LpVec3">Minecraft Wiki LpVec3 Encoding</a>
     */
    public Velocity getLpVec3(Velocity target);


}
