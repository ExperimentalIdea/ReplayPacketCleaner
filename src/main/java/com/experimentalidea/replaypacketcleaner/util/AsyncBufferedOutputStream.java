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
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;

/// A buffered output stream that writes the buffer on a separate thread.
public class AsyncBufferedOutputStream extends OutputStream {

    /// Create an AsyncBufferedOutputStream. Ideal numberOfBuffers is 3.
    public AsyncBufferedOutputStream(OutputStream outputStream, int numberOfBuffers, int sizeOfBuffer) {
        Objects.requireNonNull(outputStream, "outputStream cannot be null.");
        if (numberOfBuffers < 1) {
            throw new IllegalArgumentException("numberOfBuffers cannot be less than 1. Recommend a value of 3.");
        }
        if (sizeOfBuffer < 1) {
            throw new IllegalArgumentException("sizeOfBuffer cannot be less than 1.");
        }

        this.wrappedOutputStream = outputStream;

        this.availableBufferQueue = new ArrayBlockingQueue<>(numberOfBuffers);
        this.writeBufferQueue = new ArrayBlockingQueue<>(numberOfBuffers);

        this.activeBuffer = ByteBuffer.allocate(sizeOfBuffer);

        for (int i = 1; i < (numberOfBuffers - 1); i++) {
            availableBufferQueue.add(ByteBuffer.allocate(sizeOfBuffer));
        }

        this.writeThread = Thread.startVirtualThread(new Writer(this));
    }

    private final OutputStream wrappedOutputStream;
    private volatile boolean closed = false;

    private volatile Thread writeThread;

    private final ArrayBlockingQueue<ByteBuffer> availableBufferQueue;
    private final ArrayBlockingQueue<ByteBuffer> writeBufferQueue;

    private ByteBuffer activeBuffer;

    private volatile IOException ioException = null;


    @Override
    public void write(int i) throws IOException {
        this.checkClosedOrException();

        if (!this.activeBuffer.hasRemaining()) {
            this.switchBuffers();
        }

        this.activeBuffer.put((byte) i);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, b.length);
        this.checkClosedOrException();

        if (!this.activeBuffer.hasRemaining()) {
            this.switchBuffers();
        }

        int space = activeBuffer.remaining();
        if (space < len) {
            this.activeBuffer.put(b, off, space);
            this.write(b, off + space, len - space);
            return;
        }

        this.activeBuffer.put(b, off, len);
    }

    private void checkClosedOrException() throws IOException {
        if (this.ioException != null) {
            throw new IOException("An IOException occurred at some point in the past when data read in.", this.ioException);
        }
        if (this.closed) {
            throw new IOException("Input Stream is closed.");
        }
    }

    /// Flushes the currently active buffer and signals the write thread to terminate after all buffers in the writeBufferQueue have been processed.
    /// Returns once the write thread has terminated.
    private void flushAndTerminateWriteThread() throws IOException {
        if(this.activeBuffer.position() > 0) {
            // Flush out partially filled buffer.
            this.switchBuffers();
        }

        // Push the currently active empty buffer which will cause the write thread to terminate upon hitting it.
        this.switchBuffers();

        while (true) {
            try {
                this.writeThread.join();
                break;
            } catch (InterruptedException e) {
                // ignore
            }
        }
    }


    /// Flushes all data currently held by this output stream. Blocks until all data has been flushed or an IOException occurs.
    @Override
    public void flush() throws IOException {
        if (this.ioException != null) {
            throw new IOException("An IOException occurred at some point in the past when data was written out.", this.ioException);
        }
        if (this.closed) {
            throw new IOException("Output Stream is closed.");
        }

        this.flushAndTerminateWriteThread();

        if (this.ioException != null) {
            throw new IOException("An IOException occurred at some point after the calling of flush()", this.ioException);
        }

        // Start new write thread.
        this.writeThread = Thread.startVirtualThread(new Writer(this));
    }

    @Override
    public void close() throws IOException {
        if (!this.closed) {
            if (this.ioException != null) {
                throw new IOException("An IOException occurred at some point in the past when data was written out.", this.ioException);
            }

            this.closed = true;

            this.flushAndTerminateWriteThread();

            try {
                this.wrappedOutputStream.close();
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

    /// Takes the currently active buffer and pushes it to the writeBufferQueue so it's contents can be written out. (if it is not empty)
    /// Then takes a buffer from the availableBufferQueue to be used going forward.
    private void switchBuffers() throws IOException {
        this.writeBufferQueue.add(this.activeBuffer);
        this.activeBuffer = null;

        while (this.activeBuffer == null) {
            try {
                this.activeBuffer = this.availableBufferQueue.take();
            } catch (InterruptedException e) {
                // do nothing.
            }
        }
        if (this.ioException != null) {
            throw new IOException("An IOException occurred at some point in the past when data was written out.", this.ioException);
        }
    }


    private static class Writer implements Runnable {

        private Writer(AsyncBufferedOutputStream outputStream) {
            this.outputStream = outputStream;
        }

        private final AsyncBufferedOutputStream outputStream;

        @Override
        public void run() {
            while (true) {
                if (this.outputStream.ioException != null) {
                    return;
                }

                // Get the next buffer to be written out.
                ByteBuffer buffer;
                try {
                    buffer = this.outputStream.writeBufferQueue.take();
                } catch (InterruptedException e) {
                    continue;
                }

                buffer.flip();

                if (buffer.remaining() == 0 && this.outputStream.writeBufferQueue.isEmpty()) {
                    // Empty buffer with no more buffers currently in queue indicate that this writer thread should terminate. (writer being flushed or closed)
                    return;
                }

                // Write out the buffer.
                try {
                    this.outputStream.wrappedOutputStream.write(buffer.array(), 0, buffer.limit());
                } catch (IOException ioException) {
                    if (this.outputStream.ioException != null) {
                        this.outputStream.ioException.addSuppressed(ioException);
                    } else {
                        this.outputStream.ioException = ioException;
                    }

                    // On a IOException wake up consumer thread if it's blocked on availableBufferQueue.take()
                    buffer.clear().flip();
                    this.outputStream.availableBufferQueue.add(buffer);
                }

                // Clear & return the buffer to be reused in the future.
                buffer.clear();
                this.outputStream.availableBufferQueue.add(buffer);
            }
        }
    }

}
