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

import com.experimentalidea.replaypacketcleaner.util.AsyncBufferedOutputStream;
import com.experimentalidea.replaypacketcleaner.util.PacketByteBuffer;

import java.io.*;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.util.Objects;

public class ReplayWriter implements Closeable, AutoCloseable, Flushable {

    /**
     * Create a replay writer
     *
     * @param outputStream The output stream. Any call to this ReplayWriter's .close() method will close the provided output stream.
     */
    public ReplayWriter(OutputStream outputStream) {
        this(outputStream, false, true);
    }

    /**
     * Create a replay writer
     *
     * @param outputStream The output stream.
     * @param async        If true, a separate thread will handle writing out the data to the provided output stream.
     * @param closeable    If false, any call to this ReplayWriter's .close() method will not close the provided output stream.
     */
    public ReplayWriter(OutputStream outputStream, boolean async, boolean closeable) {
        Objects.requireNonNull(outputStream, "outputStream cannot be null");

        if (async) {
            if (closeable) {
                this.outputStream = new AsyncBufferedOutputStream(outputStream, 3, 65536);
            } else {
                this.outputStream = new AsyncBufferedOutputStream(outputStream, 3, 65536) {
                    @Override
                    public void close() throws IOException {
                        flush();
                        // do nothing - we don't want the underlying output stream to be closed in this case
                    }
                };
            }
        } else {
            if (closeable) {
                this.outputStream = new BufferedOutputStream(outputStream, 65536);
            } else {
                this.outputStream = new BufferedOutputStream(outputStream, 65536) {
                    @Override
                    public void close() throws IOException {
                        flush();
                        // do nothing - we don't want the underlying output stream to be closed in this case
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


    private final OutputStream outputStream;
    private final byte[] scratch = new byte[8];
    private long bytesWritten = 0;


    /**
     * Determine the number of bytes a varInt value requires.
     */
    public static int sizeOfVarInt(int value) {
        int size = 0;
        while (true) {
            if ((value & ~0x7F) == 0) {
                return size + 1;
            }
            value >>>= 7;
            size++;
        }
    }

    /**
     * Determine the number of bytes a varLong value requires.
     */
    public static int sizeOfVarLong(long value) {
        int size = 0;
        while (true) {
            if ((value & ~((long) 0x7F)) == 0) {
                return size + 1;
            }
            value >>>= 7;
            size++;
        }
    }

    public void writeByte(byte value) throws IOException {
        this.bytesWritten++;
        this.outputStream.write(value);
    }

    public void writeUnsignedByte(int value) throws IOException {
        this.bytesWritten++;
        this.outputStream.write(value);
    }

    public void writeByteArray(int[] values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            this.writeUnsignedByte(values[i]);
        }
    }

    public void writeBytes(ReplayReader reader, int count) throws IOException {
        for (int i = 0; i < count; i++) {
            this.writeUnsignedByte(reader.readUnsignedByte());
        }
    }

    public void writeBytes(byte[] bytes, int offset, int length) throws IOException {
        this.bytesWritten += length;
        this.outputStream.write(bytes, offset, length);
    }

    public void writeBuffer(PacketByteBuffer buffer) throws IOException {
        while (buffer.remaining() > 0) {
            this.writeUnsignedByte(buffer.getUnsignedByte());
        }
    }

    public void writeShort(short value) throws IOException {
        SHORT_HANDLE.set(this.scratch, 0, value);
        this.writeBytes(this.scratch, 0, Short.BYTES);
    }

    public void writeInt(int value) throws IOException {
        INT_HANDLE.set(this.scratch, 0, value);
        this.writeBytes(this.scratch, 0, Integer.BYTES);
    }

    public void writeLong(long value) throws IOException {
        LONG_HANDLE.set(this.scratch, 0, value);
        this.writeBytes(this.scratch, 0, Long.BYTES);
    }

    // copy/pasted from the wiki
    public void writeVarInt(int value) throws IOException {
        int lenght = 0;
        while (true) {
            if ((value & ~0x7F) == 0) {
                this.scratch[lenght++] = (byte) value;
                break;
            }

            this.scratch[lenght++] = (byte) ((value & 0x7F) | 0x80);

            // Note: >>> means that the sign bit is shifted with the rest of the number rather than being left alone
            value >>>= 7;
        }
        this.writeBytes(this.scratch, 0, lenght);
    }

    // copy/pasted from the wiki
    public void writeVarLong(long value) throws IOException {
        int lenght = 0;
        while (true) {
            if ((value & ~((long) 0x7F)) == 0) {
                this.scratch[lenght++] = (byte) value;
                break;
            }

            this.scratch[lenght++] = (byte) ((value & 0x7F) | 0x80);

            // Note: >>> means that the sign bit is shifted with the rest of the number rather than being left alone
            value >>>= 7;
        }
        this.writeBytes(this.scratch, 0, lenght);
    }

    public void writeFloat(float value) throws IOException {
        FLOAT_HANDLE.set(this.scratch, 0, value);
        this.writeBytes(this.scratch, 0, Float.BYTES);
    }

    public void writeDouble(double value) throws IOException {
        DOUBLE_HANDLE.set(this.scratch, 0, value);
        this.writeBytes(this.scratch, 0, Double.BYTES);
    }

    public void writeBoolean(boolean value) throws IOException {
        this.writeUnsignedByte(value ? 1 : 0);
    }

    /**
     * Get the total number of bytes written by this ReplayWriter since it was created.
     * If any IOExceptions have occurred since the creation of this ReplayWriter, the number of bytes written returned may be inaccurate.
     *
     * @return The total number of bytes written.
     */
    public long bytesWritten() {
        return this.bytesWritten;
    }

    public void flush() throws IOException {
        this.outputStream.flush();
    }

    public void close() throws IOException {
        this.outputStream.close();
    }


}
