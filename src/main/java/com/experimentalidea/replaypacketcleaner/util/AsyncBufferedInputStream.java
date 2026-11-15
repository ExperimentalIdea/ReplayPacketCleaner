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

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;

public class AsyncBufferedInputStream extends InputStream {

    /// Create an AsyncBufferedInputStream. Ideal numberOfBuffers is assumed 3.
    public AsyncBufferedInputStream(InputStream inputStream, int numberOfBuffers, int sizeOfBuffer) {
        Objects.requireNonNull(inputStream, "inputStream cannot be null.");
        if (numberOfBuffers < 1) {
            throw new IllegalArgumentException("numberOfBuffers cannot be less than 1. Recommend a value of 3.");
        }
        if (sizeOfBuffer < 1) {
            throw new IllegalArgumentException("sizeOfBuffer cannot be less than 1.");
        }

        this.wrappedinputStream = inputStream;

        this.availableBufferQueue = new ArrayBlockingQueue<>(numberOfBuffers);
        this.readBufferQueue = new ArrayBlockingQueue<>(numberOfBuffers);

        this.activeBuffer = ByteBuffer.allocate(sizeOfBuffer);
        // Set up first buffer to be swapped out on first read.
        // Must set limit to above 0 value as a limit of 0 indicate end of stream reached.
        this.activeBuffer.position(1);
        this.activeBuffer.limit(1);

        for (int i = 1; i < (numberOfBuffers - 1); i++) {
            readBufferQueue.add(ByteBuffer.allocate(sizeOfBuffer));
        }

        this.readThread = Thread.startVirtualThread(new Reader(this));
    }


    private final InputStream wrappedinputStream;
    private volatile boolean closed = false;

    private final Thread readThread;

    private final ArrayBlockingQueue<ByteBuffer> availableBufferQueue;
    private final ArrayBlockingQueue<ByteBuffer> readBufferQueue;

    private ByteBuffer activeBuffer;

    private volatile IOException ioException = null;


    @Override
    public int read() throws IOException {
        this.checkClosedOrException();

        if (!this.activeBuffer.hasRemaining()) {
            if (this.activeBuffer.limit() == 0) { // A buffer with the limit set to zero indicates the end of the input stream.
                return -1;
            }
            this.switchBuffers();
            return this.read();
        }

        return this.activeBuffer.get() & 0xFF;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, b.length);
        this.checkClosedOrException();

        if (len == 0) {
            return 0;
        }

        if (!this.activeBuffer.hasRemaining()) {
            if (this.activeBuffer.limit() == 0) { // A buffer with the limit set to zero indicates the end of the input stream.
                return -1;
            }
            this.switchBuffers();
            return this.read(b, off, len);
        }

        int space = activeBuffer.remaining();
        if (space < len) {
            this.activeBuffer.get(b, off, space);
            return space;
        }

        this.activeBuffer.get(b, off, len);
        return len;
    }

    private void checkClosedOrException() throws IOException {
        if (this.ioException != null) {
            throw new IOException("An IOException occurred at some point in the past when data read in.", this.ioException);
        }
        if (this.closed) {
            throw new IOException("Input Stream is closed.");
        }
    }

    @Override
    public int available() {
        if (this.activeBuffer.limit() == 0) {
            return 0;
        }

        return Math.max(this.activeBuffer.remaining(), 1);
    }


    @Override
    public void close() throws IOException {
        if (!this.closed) {
            if (this.ioException != null) {
                throw new IOException("An IOException occurred at some point in the past when data was read in.", this.ioException);
            }

            this.closed = true;

            this.readThread.interrupt();

            while (true) {
                try {
                    this.readThread.join();
                    break;
                } catch (InterruptedException e) {
                    // ignore
                }
            }
            try {
                this.wrappedinputStream.close();
            } catch (IOException ioException) {
                if (this.ioException != null) {
                    this.ioException.addSuppressed(ioException);
                } else {
                    this.ioException = ioException;
                }
            }

            if (this.ioException != null) {
                throw new IOException("An IOException occurred at some point after the calling of close().", this.ioException);
            }
        }
    }

    /// Takes the currently active buffer and pushes it to the readBufferQueue so it can be reused. (if it's contents have been fully consumed)
    /// Then takes a buffer from the availableBufferQueue to be used going forward.
    private void switchBuffers() {
        if (!this.activeBuffer.hasRemaining()) {
            if (this.activeBuffer.limit() == 0) {
                return;
            }
            this.readBufferQueue.add(this.activeBuffer);
            this.activeBuffer = null;

            while (this.activeBuffer == null) {
                try {
                    this.activeBuffer = this.availableBufferQueue.take();
                } catch (InterruptedException e) {
                    // do nothing.
                }
            }
        }
    }


    private static class Reader implements Runnable {

        private Reader(AsyncBufferedInputStream inputStream) {
            this.inputStream = inputStream;
        }

        private final AsyncBufferedInputStream inputStream;

        @Override
        public void run() {
            while (true) {
                if (this.inputStream.ioException != null || this.inputStream.closed) {
                    return;
                }

                // Get the next buffer to be filled.
                ByteBuffer buffer;
                try {
                    buffer = this.inputStream.readBufferQueue.take();
                } catch (InterruptedException e) {
                    continue;
                }

                buffer.clear();

                // Fill the buffer.
                try {
                    byte[] byteArray = buffer.array();

                    int limit = this.inputStream.wrappedinputStream.readNBytes(byteArray, 0, byteArray.length);
                    buffer.limit(limit);

                    this.inputStream.availableBufferQueue.add(buffer);

                } catch (IOException ioException) {
                    if (this.inputStream.ioException != null) {
                        this.inputStream.ioException.addSuppressed(ioException);
                    } else {
                        this.inputStream.ioException = ioException;
                    }

                    // Wake up consumer thread if it's blocked on availableBufferQueue.take()
                    buffer.clear().flip();
                    this.inputStream.availableBufferQueue.add(buffer);
                }
            }
        }

    }

}
