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
package com.experimentalidea.replaypacketcleaner.job;

import com.experimentalidea.replaypacketcleaner.util.AsyncBufferedInputStream;
import com.experimentalidea.replaypacketcleaner.util.PacketByteBuffer;
import com.experimentalidea.replaypacketcleaner.util.VariableLengthNumberException;

import java.io.*;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.util.Objects;

public class ReplayReader implements Closeable, AutoCloseable {

    /**
     * Create a replay reader
     *
     * @param inputStream The input stream. Any call to this ReplayReader's .close() method will close the provided input stream.
     */
    public ReplayReader(InputStream inputStream) {
        this(inputStream, false, true);
    }

    /**
     * Create a replay reader
     *
     * @param inputStream The input stream. The use of a {@link BufferedInputStream} with at least a buffer size of 16384 bytes is highly recommended.
     * @param closeable   If false, any call to this ReplayReader's .close() method will not close the provided input stream.
     */
    public ReplayReader(InputStream inputStream, boolean async, boolean closeable) {
        Objects.requireNonNull(inputStream, "inputStream cannot be null");

        if (async) {
            if (closeable) {
                this.inputStream = new AsyncBufferedInputStream(inputStream, 3, 65536);
            } else {
                this.inputStream = new AsyncBufferedInputStream(inputStream, 3, 65536) {
                    @Override
                    public void close() throws IOException {
                        // do nothing - we don't want the underlying input stream to be closed in this case
                    }
                };
            }
        } else {
            if (closeable) {
                this.inputStream = new BufferedInputStream(inputStream, 65536);
            } else {
                this.inputStream = new BufferedInputStream(inputStream, 65536) {
                    @Override
                    public void close() throws IOException {
                        // do nothing - we don't want the underlying input stream to be closed in this case
                    }
                };
            }
        }
    }

    private static final VarHandle SHORT_HANDLE = MethodHandles.byteArrayViewVarHandle(short[].class, ByteOrder.BIG_ENDIAN);
    private static final VarHandle INT_HANDLE = MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.BIG_ENDIAN);
    private static final VarHandle LONG_HANDLE = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.BIG_ENDIAN);
    private static final VarHandle FLOAT_HANDLE = MethodHandles.byteArrayViewVarHandle(float[].class, ByteOrder.BIG_ENDIAN);
    private static final VarHandle DOUBLE_HANDLE = MethodHandles.byteArrayViewVarHandle(double[].class, ByteOrder.BIG_ENDIAN);


    private final InputStream inputStream;
    private final byte[] scratch = new byte[8];
    private long bytesRead = 0;


    public int readUnsignedByte() throws IOException {
        int byteRead = this.inputStream.read();
        // Initially implemented the end of input stream check using inputStream.available() == 0,
        // but when profiling I found out that 30% of the total execution time for a job was being burned on this single check.
        // Testing with a set replay confirmed the improved execution time, dropping from 233 seconds to 178 seconds.
        // In hindsight, the performance cost of .available() makes a lot of sense. Just didn't think anything of it with my initial implementation.
        // Leaving this note here to ensure I don't forget this.
        if (byteRead == -1) {
            throw new EOFException();
        }
        this.bytesRead++;
        return byteRead & 0xff;
    }

    public byte readByte() throws IOException {
        return (byte) this.readUnsignedByte();
    }

    public int[] readByteArray(int size) throws IOException {
        int[] arrayOfBytes = new int[size];
        for (int i = 0; i < size; i++) {
            arrayOfBytes[i] = this.readUnsignedByte();
        }
        return arrayOfBytes;
    }

    public void readBytes(byte[] bytes, int offset, int length) throws IOException {
        this.bytesRead += length;
        int count = this.inputStream.read(bytes, offset, length);
        if (count == length) {
            return;
        }

        this.continueReadingBytes(bytes, count, length);
    }

    public void readBuffer(PacketByteBuffer buffer, int length) throws IOException {
        for(int i = 0; i < length; i++) {
            buffer.putByte(this.readByte());
        }
    }

    private void continueReadingBytes(byte[] bytes, int initialRead, int length) throws IOException {
        if (initialRead < 0) {
            throw new EOFException();
        }
        int total = initialRead;
        while (total < length) {
            int count = this.inputStream.read(bytes, total, length - total);
            if (count < 0) {
                throw new EOFException();
            }
            total += count;
        }
    }

    public short readShort() throws IOException {
        this.readBytes(this.scratch, 0, Short.BYTES);
        return (short) SHORT_HANDLE.get(this.scratch, 0);
    }

    public int readInt() throws IOException {
        this.readBytes(this.scratch, 0, Integer.BYTES);
        return (int) INT_HANDLE.get(this.scratch, 0);
    }

    public long readLong() throws IOException {
        this.readBytes(this.scratch, 0, Long.BYTES);
        return (long) LONG_HANDLE.get(this.scratch, 0);
    }

    // copy/pasted from the wiki
    public int readVarInt() throws IOException, VariableLengthNumberException {
        int value = 0;
        int position = 0;
        byte currentByte;

        while (true) {
            currentByte = this.readByte();
            value |= (currentByte & 0x7F) << position;

            if ((currentByte & 0x80) == 0) break;

            position += 7;

            if (position >= 32) throw new VariableLengthNumberException("VarInt is too big");
        }

        return value;
    }

    // copy/pasted from the wiki
    public long readVarLong() throws IOException, VariableLengthNumberException {
        long value = 0;
        int position = 0;
        byte currentByte;

        while (true) {
            currentByte = this.readByte();
            value |= (long) (currentByte & 0x7F) << position;

            if ((currentByte & 0x80) == 0) break;

            position += 7;

            if (position >= 64) throw new VariableLengthNumberException("VarLong is too big");
        }

        return value;
    }

    public float readFloat() throws IOException {
        this.readBytes(this.scratch, 0, Float.BYTES);
        return (float) FLOAT_HANDLE.get(this.scratch, 0);
    }

    public double readDouble() throws IOException {
        this.readBytes(this.scratch, 0, Double.BYTES);
        return (double) DOUBLE_HANDLE.get(this.scratch, 0);
    }

    public boolean readBoolean() throws IOException {
        return this.readUnsignedByte() != 0;
    }

    /**
     * Get the total number of bytes read/skipped by this ReplayReader since it was created.
     * If any IOExceptions have occurred since the creation of this ReplayReader, the number of bytes read returned may be inaccurate.
     *
     * @return The total number of bytes that have been read/skipped.
     */
    public long bytesRead() {
        return this.bytesRead;
    }

    public int available() throws IOException {
        return this.inputStream.available();
    }

    public long skip(long n) throws IOException {
        long skipped = this.inputStream.skip(n);
        this.bytesRead += skipped;
        return skipped;
    }

    public void close() throws IOException {
        this.inputStream.close();
    }


}
