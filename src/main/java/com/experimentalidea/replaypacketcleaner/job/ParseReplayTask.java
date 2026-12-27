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

import com.experimentalidea.replaypacketcleaner.util.IntArrayList;
import com.experimentalidea.replaypacketcleaner.Log;
import com.experimentalidea.replaypacketcleaner.packet.Packet;
import com.experimentalidea.replaypacketcleaner.packet.RemoveEntitiesPacket;
import com.experimentalidea.replaypacketcleaner.packet.SetPassengersPacket;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketListener;
import com.experimentalidea.replaypacketcleaner.packet.process.PacketProcessor;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;
import com.experimentalidea.replaypacketcleaner.protocol.Protocol;
import com.experimentalidea.replaypacketcleaner.protocol.Version;
import com.experimentalidea.replaypacketcleaner.util.PacketByteBuffer;

import java.io.IOException;
import java.util.*;

public class ParseReplayTask implements Runnable, PacketInserter {


    public ParseReplayTask(Job job, ReplayReader replayReader, long sourceReplaySizeBytes, ReplayWriter replayWriter, Protocol protocol) {
        Objects.requireNonNull(job, "job cannot be null");
        Objects.requireNonNull(replayReader, "replayReader cannot be null");
        Objects.requireNonNull(replayWriter, "replayWriter cannot be null");
        Objects.requireNonNull(protocol, "protocol cannot be null");

        this.job = job;
        this.reader = replayReader;
        this.sourceReplaySizeBytes = sourceReplaySizeBytes;
        this.writer = replayWriter;
        this.protocol = protocol;
        this.protocolVersion = this.protocol.getProtocolVersion();

        this.playPacketProcessors = PacketType.Play.createPacketProcessors(this.protocol);
    }


    private final long sourceReplaySizeBytes;
    private final Protocol protocol;
    private final int protocolVersion;

    private final Job job;

    private final ReplayReader reader;
    private final ReplayWriter writer;

    private final EnumMap<PacketType.Play, PacketProcessor> playPacketProcessors;

    /// Holds a count of the current number of packets read from the source replay.
    /// This does not reflect number of packets written out nor does it increment for newly inserted packets.
    private long packetIndex = 0;

    /// Packets to be inserted into
    private final List<Packet> insertPacketsQueue = new LinkedList<>();

    /**
     * Every X number of packets, the TaskProgress will be updated.
     */
    private static final int taskProgressUpdateFrequency = 512;


    public void registerPacketListeners(PacketListener... packetListeners) {
        for (PacketType.Play type : PacketType.Play.values()) {
            PacketProcessor packetProcessor = this.playPacketProcessors.get(type);
            packetProcessor.registerListeners(packetListeners);
        }
    }


    @Override
    public void run() {
        try {
            // ReplayMod file header
            this.passthroughHeader();

            // Passthrough the login/configuration connection phase packets if required by the protocol
            if (this.protocolVersion > Version.MC_1_20_1) {
                this.passthroughConfigurationPackets();
            } else if (this.protocolVersion > Version.MC_1_15_2) { // Appears replays already start in the Play connection state for 1.15.2 & older. (1.16.0 untested)
                this.passthroughLoginPackets();
            }

            int previousTimestamp = 0;
            PacketByteBuffer buffer = new PacketByteBuffer(128);

            // Only continue parsing packets so long as data is available and this job isn't canceled.
            while ((this.sourceReplaySizeBytes - this.reader.bytesRead()) != 0 && !this.job.isCanceled()) {

                // Update the task progress tracker every X number of packets.
                if (this.packetIndex % ParseReplayTask.taskProgressUpdateFrequency == 0) {
                    // For some reason, using ((double)this.reader.bytesRead() / this.sourceReplaySizeBytes) can yield unexpected values during the first few cycles.
                    // Like "610860.0 / 4086648608L = 1.4947700636756093E-4" instead of "0.000149477" for example.
                    // Not sure why at this time. Maybe some sort of precision or overflow issue?
                    // Anyways, going for this below as it doesn't require conversion of value types back and forth.
                    this.job.setProgress((int) ((this.reader.bytesRead() * Job.MAX_PROGRESS_VALUE) / this.sourceReplaySizeBytes));
                }

                // It's possible that if a replay recording crashed and was recovered, that the last packet may not be fully written.
                // In such case, the incomplete packet data from the source replay should be disregarded.
                if ((this.sourceReplaySizeBytes - this.reader.bytesRead()) < 9) {
                    Log.warning("Job #" + this.job.getJobNumber() + ": Last packet is missing data. Expected at least another 9 bytes, only " + (this.sourceReplaySizeBytes - this.reader.bytesRead()) + " bytes remain. Disregarding the last packet.");
                    break;
                }

                // ReplayMod timestamp (in milliseconds since the beginning of this replay)
                int timeStamp = this.reader.readInt();

                // Size of currentPacketID plus the packet data in bytes. Not a varInt!!! ReplayMod saves the size as a normal integer.
                int packetSize = this.reader.readInt();

                // Checking again - See above for explanation.
                if ((this.sourceReplaySizeBytes - this.reader.bytesRead()) < packetSize) {
                    Log.warning("Job #" + this.job.getJobNumber() + ": Last packet is missing data. Expected another " + packetSize + " bytes, only " + (this.sourceReplaySizeBytes - this.reader.bytesRead()) + " bytes remain. Disregarding the last packet.");
                    break;
                }

                long startingBytesRead = reader.bytesRead();  // current - starting = total read so far for this packet after reading the packet size.

                int packetID = this.reader.readVarInt();
                int packetIDSize = (int) (this.reader.bytesRead() - startingBytesRead);
                int packetDataSize = packetSize - packetIDSize;

                PacketType.Play packetType = this.protocol.getPlayPacketType(packetID);

                // Detect Start Configuration packets and jump ahead to when the connect state is in the "Play" phase again.
                if (packetType == PacketType.Play.START_CONFIGURATION) {
                    this.writePacketHeader(timeStamp, packetSize, packetID); // There is no data with this packet.
                    this.passthroughConfigurationPackets();
                    continue; // TODO: Detect replays that end in a "Configuration" connect state. Currently the job will fail if the replay ends in this state. (probably could only occur in crashed and recovered replays)
                }

                PacketProcessor packetProcessor = this.playPacketProcessors.get(packetType);
                // If no handler exists, or no listeners exist in the handler, just passthrough this packet.
                if (this.playPacketProcessors.get(packetType).listenersRegistered() == 0) {
                    this.writePacketHeader(timeStamp, packetSize, packetID);
                    this.writer.writeBytes(this.reader, packetDataSize);

                    // Prepare for next cycle.
                    this.packetIndex++;
                    previousTimestamp = timeStamp;

                    continue;
                }

                // Clears buffer, Reads in bytes from the reader, and flips the buffer so it's ready to be read from.
                this.fillBuffer(buffer, packetDataSize);

                // Packet is deserialized, listeners interact, and packet data is serialized back into the provided buffer if a listener hasn't canceled writing out the packet.
                Packet packet = packetProcessor.processPacket(this.packetIndex, timeStamp, packetType, buffer);

                // Workaround for protocol 775. Only in this single protocol version entities must be removed one at a time.
                if (this.protocolVersion == Version.MC_1_17_0 && packetType == PacketType.Play.REMOVE_ENTITIES) {
                    int removeEntitiesTimestamp = packet.getTimestamp();
                    IntArrayList entityIDs = ((RemoveEntitiesPacket) packet).getEntityIDs();
                    // First id is already in the buffer waiting to be written out.
                    // If the length is greater than 1 then we will insert new Remove Entity Packets for each remaining ID.
                    for (int i = 1; i < entityIDs.size(); i++) {
                        this.insertPacketNext(new RemoveEntitiesPacket(this.packetIndex, removeEntitiesTimestamp, new int[]{entityIDs.get(i)}));
                    }
                }

                // Write out packets due to be inserted before this one is written out. (if any are available)
                this.writeInsertedPackets(previousTimestamp, timeStamp);

                // The buffer will already be flipped and ready for reading if the packet isn't canceled.
                if (!packet.isWriteCanceled()) {
                    this.writePacketFull(timeStamp, packetIDSize + buffer.remaining(), packetID, buffer);
                }

                // Prepare for next cycle.
                this.packetIndex++;
                previousTimestamp = timeStamp;
                buffer.clear();
            }

            // It's possible there could be packets due to be inserted at the end. But since it's the end of the replay we won't bother writing them out.
            //this.writeInsertedPackets(previousTimestamp, previousTimestamp);

            // Close the replay writer & reader (in that order)
            this.writer.close();
            this.reader.close();

            if (!this.job.isCanceled()) {
                this.job.setProgress(Job.MAX_PROGRESS_VALUE - 1);
            }

        } catch (Exception exception) {
            try {
                // Close the replay writer & reader (in that order)
                this.writer.close();
                this.reader.close();
            } catch (IOException ioException) {
                exception.addSuppressed(ioException);
            }
            // Rethrow the exception. To be handled by the ReplayJob instance caller.
            // Logging and setting job status to FAILED is handled over there too.
            throw new RuntimeException(exception);
        }
    }


    private void passthroughHeader() throws IOException {
        // replay file header
        this.writer.writeInt(this.reader.readInt());
        int length = this.reader.readInt();
        this.writer.writeInt(length);
        this.writer.writeBytes(this.reader, length);
        // end header
    }

    /**
     * Passes through all the "configuration" phase packets from the writer to the reader.
     * Stops and returns upon hitting the packet that changes the state to "play".
     */
    private void passthroughConfigurationPackets() throws IOException {
        // The configuration phase.
        while (true) {
            int timeStamp = this.reader.readInt();
            int packetSize = this.reader.readInt();
            int packetID = this.reader.readVarInt();

            this.writer.writeInt(timeStamp);
            this.writer.writeInt(packetSize);
            this.writer.writeVarInt(packetID);

            this.writer.writeBytes(this.reader, packetSize - ReplayWriter.sizeOfVarInt(packetID));

            // Add the total number of bytes the being passed through. - this is used for some basic error checking.
            //      this.totalSizeOfLastPacketWritten += 8 + packetIDVarIntSize + data.length; todo: re add?

            if (packetID == this.protocol.getConfigurationPacketID(PacketType.Configuration.FINISH_CONFIGURATION)) {
                // Now at the "play" state.
                break;
            }
        }
    }

    /**
     * Passes through all the "login" phase packets from the writer to the reader.
     * Stops and returns upon hitting the packet that changes the state to "play".
     */
    private void passthroughLoginPackets() throws IOException {
        // The login  phase.
        while (true) {
            int timeStamp = this.reader.readInt();
            int packetSize = this.reader.readInt();
            int packetID = this.reader.readVarInt();

            this.writer.writeInt(timeStamp);
            this.writer.writeInt(packetSize);
            this.writer.writeVarInt(packetID);

            this.writer.writeBytes(this.reader, packetSize - ReplayWriter.sizeOfVarInt(packetID));

            if (packetID == this.protocol.getLoginPacketID(PacketType.Login.LOGIN_SUCCESS)) {
                // Now at the "play" state.
                break;
            }
        }
    }

    /**
     * Write out a packet header in one line instead of three.
     * This method must be used for writing the packet header, or the replay job will likely throw an error.
     *
     * @param timeStamp  Integer value.
     * @param packetSize Integer value. The written size (in bytes) for the packetID plus packet data.
     * @param packetID   Variable Integer value. (uses 1-2 bytes typically)
     */
    private void writePacketHeader(int timeStamp, int packetSize, int packetID) throws IOException {
        this.writer.writeInt(timeStamp);
        this.writer.writeInt(packetSize);
        // this.totalSizeOfLastPacketWritten += 8 + packetSize; // Total number of bytes the full packet should be. - this is used for some basic error checking. todo re add?
        this.writer.writeVarInt(packetID);

    }

    /**
     * todo remove?
     * Write out a full packet in one line instead of four.
     *
     * @param timeStamp        Integer value.
     * @param packetSize       Integer value. The written size (in bytes) for the packetID plus packet data.
     * @param packetID         Variable Integer value. (uses 1-2 bytes typically)
     * @param packetDataBuffer PacketByteBuffer containing bytes representing the packet data. Buffer must be in a ready to read from state.
     */
    private void writePacketFull(int timeStamp, int packetSize, int packetID, PacketByteBuffer packetDataBuffer) throws IOException {
        this.writePacketHeader(timeStamp, packetSize, packetID);
        this.writer.writeBuffer(packetDataBuffer);
    }

    /// Clears and fills the provided buffer
    private void fillBuffer(PacketByteBuffer buffer, int dataSize) throws IOException {
        buffer.clear();
        for (int i = 0; i < dataSize; i++) {
            buffer.putUnsignedByte(this.reader.readUnsignedByte());
        }
        buffer.flip();
    }


    @Override
    public void insertPacketNow(Packet packet) {
        this.insertPacketAfter(packet, Math.max(0, this.packetIndex - 1)); // Packet 0 is always a required Login (play) packet. No packets may go before it or else the replay will fail to load in ReplayMod.
    }

    @Override
    public void insertPacketNext(Packet packet) {
        this.insertPacketAfter(packet, this.packetIndex);
    }

    private void insertPacketAfter(Packet packet, long packetIndex) {
        Objects.requireNonNull(packet, "Packet cannot be null");
        if (packet.isReadOnly()) {
            throw new UnsupportedOperationException("Provided packet is read-only and cannot be inserted.");
        }

        // Fix packet objects handled by dynamic packet processor:
        // Set Passengers
        if (this.protocolVersion < Version.MC_1_9_0 && packet instanceof SetPassengersPacket) {
            packet.setPacketType(PacketType.Play.LINK_ENTITIES);
        }

        if (!this.playPacketProcessors.get(packet.getPacketType()).isPacketValid((packet))) {
            throw new IllegalStateException("Provided packet is not in a valid state.");
        }

        packet.setPacketIndex(packetIndex);
        this.insertPacketsQueue.add(packet);
    }


    /// Write out all inserted new packets that should be written out on this packet index
    private void writeInsertedPackets(int previousTimestamp, int nextTimestamp) throws IOException {
        if (this.insertPacketsQueue.isEmpty()) {
            return;
        }

        Iterator<Packet> iterator = this.insertPacketsQueue.iterator();
        List<Packet> packetsToInsert = new ArrayList<>(this.insertPacketsQueue.size());

        // pull packets that are to be inserted now.
        while (iterator.hasNext()) {
            Packet packet = iterator.next();
            if (packet.getPacketIndex() < this.packetIndex) {

                // Ensure the packet's timestamp is within the bounds of the last packet read and the current.
                int timestamp = packet.getTimestamp();
                if (timestamp < previousTimestamp) {
                    packet.setTimestamp(previousTimestamp);
                } else if (timestamp > nextTimestamp) {
                    packet.setTimestamp(nextTimestamp);
                }

                packetsToInsert.add(packet);
                iterator.remove();
            }
        }

        if (packetsToInsert.isEmpty()) {
            return;
        }

        // If inserting more than one packet, sort by timestamp (ascending).
        if (packetsToInsert.size() > 1) {
            packetsToInsert.sort(Comparator.comparing(Packet::getTimestamp));
        }

        // Write out packet(s)
        PacketByteBuffer insertBuffer = new PacketByteBuffer(64);
        for (Packet packet : packetsToInsert) {
            PacketProcessor insertPacketProcessor = this.playPacketProcessors.get(packet.getPacketType());
            if (insertPacketProcessor != null) {
                insertPacketProcessor.serializePacket(packet, insertBuffer);
                int packetID = this.protocol.getPlayPacketID(packet.getPacketType());
                this.writePacketHeader(packet.getTimestamp(), insertBuffer.remaining() - ReplayWriter.sizeOfVarInt(packetID), packetID);
                this.writer.writeBuffer(insertBuffer);

                // Reset buffer so it's ready for reuse.
                insertBuffer.clear();

                // Workaround for protocol 775. Only in this single protocol version entities must be removed one at a time.
                if (this.protocolVersion == Version.MC_1_17_0 && packet.getPacketType() == PacketType.Play.REMOVE_ENTITIES) {
                    long removeEntitiesIndex = packet.getPacketIndex();
                    int removeEntitiesTimestamp = packet.getTimestamp();
                    IntArrayList entityIDs = ((RemoveEntitiesPacket) packet).getEntityIDs();
                    // First id already written. If the length is greater than 1 then we will insert new Remove Entity Packets for each remaining ID.
                    for (int i = 1; i < entityIDs.size(); i++) {
                        insertPacketProcessor.serializePacket(new RemoveEntitiesPacket(removeEntitiesIndex, removeEntitiesTimestamp, new int[]{entityIDs.get(i)}), insertBuffer);
                        this.writePacketHeader(packet.getTimestamp(), insertBuffer.remaining() - ReplayWriter.sizeOfVarInt(packetID), packetID);
                        this.writer.writeBuffer(insertBuffer);

                        insertBuffer.clear();
                    }
                }
            }
        }
    }


}
