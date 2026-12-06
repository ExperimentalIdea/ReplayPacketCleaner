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

import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * A Packet Byte Buffer encapsulates a {@link ByteBuffer} and provides additional useful methods for packet deserialization and serialization.
 * The internally held ByteBuffer is never exposed and should it be filled over its initial/current capacity, a new replacement ByteBuffer of 2x capacity will be created and existing data copied automatically.
 *
 * @see com.experimentalidea.replaypacketcleaner.util.PacketReadBuffer
 * @see com.experimentalidea.replaypacketcleaner.util.PacketWriteBuffer
 */
public class PacketByteBuffer implements PacketReadBuffer, PacketWriteBuffer {

    /**
     * Creates an {@link PacketByteBuffer} with the specified initial capacity.
     *
     * @param initialCapacity The capacity this PacketByteBuffer should be initialized with.
     */
    public PacketByteBuffer(int initialCapacity) {
        this.buffer = ByteBuffer.allocate(Math.max(initialCapacity, 32));
    }

    /// Used for getting and setting String values.
    private static final int MAX_STRING_BYTES_LENGTH = 32767;

    /// Used for getting and putting LpVec3 data.
    private static final double MAX_QUANTIZED_VALUE = 32766.0;
    private static final long CONTINUATION_FLAG = 0x04L;
    private static final long SCALE_BITS = 0x03L;

    private ByteBuffer buffer;


    /**
     * Ensures the internal byte buffer has enough free capacity to store the specified number of elements.
     *
     * @param minCapacity The amount the freely available capacity required from the internal byte buffer.
     *                    If necessary, the internal byte buffer will grow by a factor of 2 if the required space isn't currently available.
     * @throws BufferOverflowException If the requested available capacity exceeds Integer.MAX_VALUE - 8. (Assumed maximum array length)
     */
    private void ensureCapacity(int minCapacity) {
        long capacity = this.buffer.capacity();
        if ((capacity - this.buffer.position()) < minCapacity) {

            // If already at max capacity, then there is nothing more that it can be expanded to.
            // This should never occur in RPC as the data the packet buffer will be handling is far below the max limit.
            if (capacity == (Integer.MAX_VALUE - 8)) {
                throw new BufferOverflowException();
            }

            capacity = Math.min(capacity * 2, Integer.MAX_VALUE - 8);

            ByteBuffer newBuffer = this.buffer.isDirect() ? ByteBuffer.allocateDirect((int) capacity) : ByteBuffer.allocate((int) capacity);
            this.buffer.flip();
            newBuffer.put(this.buffer);
            this.buffer = newBuffer;
        }
    }

    /**
     * Clears the ByteBuffer internally held by this PacketByteBuffer.
     * <p>
     * This method just calls the internal ByteBuffer's <code>.clear()</code>
     *
     * @see ByteBuffer
     *
     */
    public void clear() {
        this.buffer.clear();
    }

    /**
     * Prepares the ByteBuffer internally held by this PacketByteBuffer to be read from.
     * <p>
     * This method just calls the internal ByteBuffer's <code>.flip()</code>
     *
     * @see ByteBuffer
     *
     */
    public void flip() {
        this.buffer.flip();
    }

    @Override
    public void rewind() {
        this.buffer.rewind();
    }

    @Override
    public int remaining() {
        return this.buffer.remaining();
    }

    @Override
    public int position() {
        return this.buffer.position();
    }

    @Override
    public void skip(int numberOfBytes) {
        int newPosition = this.buffer.position() + numberOfBytes;
        if (newPosition > this.buffer.limit()) {
            throw new BufferUnderflowException();
        }
        this.buffer.position(newPosition);
    }


    @Override
    public boolean getBoolean() {
        return this.buffer.get() != 0;
    }

    @Override
    public void putBoolean(boolean value) {
        this.ensureCapacity(1);
        this.buffer.put((byte) (value ? 1 : 0));
    }

    @Override
    public int getUnsignedByte() {
        return (int) this.buffer.get() & 0xff;
    }

    @Override
    public void putUnsignedByte(int value) {
        this.ensureCapacity(1);
        this.buffer.put((byte) (value & 0xff));
    }

    @Override
    public byte getByte() {
        return this.buffer.get();
    }

    @Override
    public void putByte(byte value) {
        this.ensureCapacity(1);
        this.buffer.put(value);
    }

    public byte[] getByteArray(int numberOfBytes) {
        if (numberOfBytes > this.buffer.remaining()) {
            throw new BufferUnderflowException();
        }
        byte[] bytes = new byte[numberOfBytes];
        for (int i = 0; i < numberOfBytes; i++) {
            bytes[i] = this.buffer.get();
        }
        return bytes;
    }

    public void putByteArray(byte[] values) {
        for (int i = 0; i < values.length; i++) {
            this.buffer.put(values[i]);
        }
    }

    @Override
    public short getShort() {
        return this.buffer.getShort();
    }

    @Override
    public void putShort(short value) {
        this.ensureCapacity(2);
        this.buffer.putShort(value);
    }

    @Override
    public int getInt() {
        return this.buffer.getInt();
    }

    @Override
    public void putInt(int value) {
        this.ensureCapacity(4);
        this.buffer.putInt(value);
    }

    // copy/pasted from the wiki
    @Override
    public int getVarInt() throws VariableLengthNumberException {
        int value = 0;
        int position = 0;
        byte currentByte;

        while (true) {
            currentByte = this.getByte();
            value |= (currentByte & 0x7F) << position;

            if ((currentByte & 0x80) == 0) break;

            position += 7;

            if (position >= 32) {
                throw new VariableLengthNumberException("VarInt is too big");
            }
        }

        return value;
    }

    // copy/pasted from the wiki
    @Override
    public void putVarInt(int value) {
        while (true) {
            if ((value & ~0x7F) == 0) {
                this.putUnsignedByte(value);
                return;
            }

            this.putUnsignedByte((value & 0x7F) | 0x80);

            // Note: >>> means that the sign bit is shifted with the rest of the number rather than being left alone
            value >>>= 7;
        }
    }


    @Override
    public long getLong() {
        return this.buffer.getLong();
    }

    @Override
    public void putLong(long value) {
        this.ensureCapacity(8);
        this.buffer.putLong(value);
    }

    // copy/pasted from the wiki
    @Override
    public long getVarLong() throws VariableLengthNumberException {
        long value = 0;
        int position = 0;
        byte currentByte;

        while (true) {
            currentByte = this.getByte();
            value |= (long) (currentByte & 0x7F) << position;

            if ((currentByte & 0x80) == 0) break;

            position += 7;

            if (position >= 64) {
                throw new VariableLengthNumberException("VarLong is too big");
            }
        }

        return value;
    }

    // copy/pasted from the wiki
    @Override
    public void putVarLong(long value) {
        while (true) {
            if ((value & ~((long) 0x7F)) == 0) {
                this.putUnsignedByte((int) value);
                return;
            }

            this.putUnsignedByte((int) ((value & 0x7F) | 0x80));

            // Note: >>> means that the sign bit is shifted with the rest of the number rather than being left alone
            value >>>= 7;
        }
    }

    @Override
    public float getFloat() {
        return this.buffer.getFloat();
    }

    @Override
    public void putFloat(float value) {
        this.ensureCapacity(4);
        this.buffer.putFloat(value);
    }

    @Override
    public double getDouble() {
        return this.buffer.getDouble();
    }

    @Override
    public void putDouble(double value) {
        this.ensureCapacity(8);
        this.buffer.putDouble(value);
    }

    @Override
    public String getString() throws StringLengthException {
        int byteLength = this.getVarInt();

        if (byteLength < 0) {
            throw new StringLengthException("VarInt prefix specifies a negative length of characters for this string");
        }
        if (byteLength > MAX_STRING_BYTES_LENGTH) {
            throw new StringLengthException("VarInt prefix specifies too many bytes for a valid length string");
        }
        if (this.remaining() < byteLength) {
            throw new BufferUnderflowException();
        }

        byte[] strBytes = new byte[byteLength];
        this.buffer.get(strBytes);
        return new String(strBytes, StandardCharsets.UTF_8);
    }

    @Override
    public void putString(String string) throws StringLengthException {
        Objects.requireNonNull(string, "String value cannot be null");
        byte[] strBytes = string.getBytes(StandardCharsets.UTF_8);
        if (strBytes.length > MAX_STRING_BYTES_LENGTH) {
            throw new StringLengthException("Length of string value in bytes is too big");
        }
        this.putVarInt(strBytes.length);
        this.putByteArray(strBytes);
    }


    @Override
    public Position getPosition(Position.Encoding positionEncoding, Position target) {
        long position = this.buffer.getLong();
        long x, y, z;
        switch (positionEncoding) {
            case XZY -> {
                x = position >> 38;
                y = position << 52 >> 52;
                z = position << 26 >> 38;
            }
            case XYZ -> {
                x = position >> 38;
                y = (position >> 26) & 0xFFF;
                z = position << 38 >> 38;
            }
            default -> throw new NullPointerException("Provided position encoding is invalid or otherwise null.");
        }
        if (target == null) {
            target = new Position.PositionHolder((int) x, (int) y, (int) z);
        } else {
            target.setPositionX((int) x);
            target.setPositionY((int) y);
            target.setPositionZ((int) z);
        }
        return target;
    }

    @Override
    public void putPosition(Position source, Position.Encoding positionEncoding) {
        Objects.requireNonNull(source, "Position source value cannot be null");
        long position = 0;
        long x = source.getPositionX();
        long y = source.getPositionY();
        long z = source.getPositionZ();
        switch (positionEncoding) {
            case XZY -> position = ((x & 0x3FFFFFF) << 38) | ((z & 0x3FFFFFF) << 12) | (y & 0xFFF);
            case XYZ -> position = ((x & 0x3FFFFFF) << 38) | ((y & 0xFFF) << 26) | (z & 0x3FFFFFF);
            default -> throw new NullPointerException("Provided position encoding is invalid or otherwise null.");
        }
        this.putLong(position);
    }

    @Override
    public Location getLocation(Location target) {
        target.setLocationX(this.getDouble());
        target.setLocationY(this.getDouble());
        target.setLocationZ(this.getDouble());
        return target;
    }

    @Override
    public void putLocation(Location source) {
        this.putDouble(source.getLocationX());
        this.putDouble(source.getLocationY());
        this.putDouble(source.getLocationZ());
    }


    private double velocityConvertShort(short value) {
        return value / 8000.0;
    }

    @Override
    public Velocity getVelocity(Velocity target) {
        target.setVelocityX(this.velocityConvertShort(this.getShort()));
        target.setVelocityY(this.velocityConvertShort(this.getShort()));
        target.setVelocityZ(this.velocityConvertShort(this.getShort()));
        return target;
    }

    private short velocityConvertDouble(double value) {
        return (short) Math.clamp(Math.round(value * 8000.0), Short.MIN_VALUE, Short.MAX_VALUE);
    }

    @Override
    public void putVelocity(Velocity source) {
        this.putShort(this.velocityConvertDouble(source.getVelocityX()));
        this.putShort(this.velocityConvertDouble(source.getVelocityY()));
        this.putShort(this.velocityConvertDouble(source.getVelocityZ()));
    }

    private double unpack(long value) {
        return Math.min((double) (value & 32767L), MAX_QUANTIZED_VALUE) * 2.0 / MAX_QUANTIZED_VALUE - 1.0;
    }

    // Copy/pasted from the wiki.
    @Override
    public Velocity getLpVec3(Velocity target) {
        int byte1 = this.getUnsignedByte();
        if (byte1 == 0) {
            target.setVelocityX(0.0);
            target.setVelocityY(0.0);
            target.setVelocityZ(0.0);
            return target;
        }

        int byte2 = this.getUnsignedByte();
        long bytes3To6 = Integer.toUnsignedLong(this.getInt());
        long packed = (bytes3To6 << 16) | (long) (byte2 << 8) | (long) byte1;
        long scaleFactor = (long) byte1 & SCALE_BITS;
        if ((byte1 & CONTINUATION_FLAG) != 0) {
            scaleFactor |= Integer.toUnsignedLong(this.getVarInt()) << 2L;
        }

        double scaleFactorD = (double) scaleFactor;

        target.setVelocityX(this.unpack(packed >> 3L) * scaleFactorD);
        target.setVelocityY(this.unpack(packed >> 18L) * scaleFactorD);
        target.setVelocityZ(this.unpack(packed >> 33L) * scaleFactorD);
        return target;
    }

    private long pack(double value) {
        return Math.round((value * 0.5 + 0.5) * MAX_QUANTIZED_VALUE);
    }

    // Copy/pasted from the wiki.
    @Override
    public void putLpVec3(Velocity source) {
        double x = source.getVelocityX();
        double y = source.getVelocityY();
        double z = source.getVelocityZ();

        double maxCoordinate = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));

        // Checking for NaN values in our maxCoordinate
        if (Double.isNaN(maxCoordinate) || maxCoordinate < 1.0d / MAX_QUANTIZED_VALUE) {
            this.putByte((byte) 0);
        } else {
            long scaleFactor = (long) Math.ceil(maxCoordinate);
            boolean needContinuation = (scaleFactor & SCALE_BITS) != scaleFactor;

            long packedScale = needContinuation ? scaleFactor & SCALE_BITS | CONTINUATION_FLAG : scaleFactor;
            long packedX = pack(x / (double) scaleFactor) << 3L;
            long packedY = pack(y / (double) scaleFactor) << 18L;
            long packedZ = pack(z / (double) scaleFactor) << 33L;
            long packed = packedZ | packedY | packedX | packedScale;

            this.putByte((byte) packed);
            this.putByte((byte) (packed >> 8L));
            this.putInt((int) (packed >> 16L));
            if (needContinuation) {
                this.putVarInt((int) (scaleFactor >> 2L));
            }
        }
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PacketByteBuffer that = (PacketByteBuffer) o;
        if (this.buffer.limit() != that.buffer.limit()) {
            return false;
        }
        if (this.buffer.position() != that.buffer.position()) {
            return false;
        }

        for (int i = this.buffer.position(); i < this.buffer.limit(); i++) {
            if (this.buffer.get(i) != that.buffer.get(i)) {
                return false;
            }
        }
        return true;
    }


}
