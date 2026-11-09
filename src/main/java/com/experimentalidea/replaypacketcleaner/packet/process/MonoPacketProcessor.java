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
package com.experimentalidea.replaypacketcleaner.packet.process;

import com.experimentalidea.replaypacketcleaner.Log;
import com.experimentalidea.replaypacketcleaner.util.PacketByteBuffer;
import com.experimentalidea.replaypacketcleaner.util.PacketReadBuffer;
import com.experimentalidea.replaypacketcleaner.util.PacketWriteBuffer;
import com.experimentalidea.replaypacketcleaner.packet.Packet;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketHandler;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketListener;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketPriority;
import com.experimentalidea.replaypacketcleaner.packet.listener.RegisteredPacketListener;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.lang.invoke.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

public abstract class MonoPacketProcessor<T extends Packet> implements PacketProcessor {

    public MonoPacketProcessor(T packet) {
        this.packet = packet;
    }

    protected final T packet;

    private final List<RegisteredPacketListener> registeredListeners = new ArrayList<>();
    private final List<PacketListener> alreadyRegisteredListeners = new ArrayList<>();


    // Size is not passed through as the buffer provides the number of bytes this packet's data is.
    @Override
    public Packet processPacket(long packetIndex, int timestamp, PacketType.Play packetType, PacketByteBuffer buffer) {
        // prepare basic info
        this.packet.setWriteCanceled(false);
        this.packet.setPacketIndex(packetIndex);
        this.packet.setTimestamp(timestamp);
        this.packet.setPacketType(packetType);

        try {
            // Buffer is already in a ready to read state here!
            this.deserialize(buffer, this.packet);

            // Check to catch if the freshly deserialize packet is in an "invalid state".
            // This exception being thrown here indicates an issue with how RPC deserialize and/or validates the packet.
            if (!this.isValid(this.packet)) {
                throw new IllegalStateException("Freshly deserialize packet is in an\"invalid state\". Packet: " + this.packet.toString());
            }

            // Process listeners
            for (int i = 0; i < this.registeredListeners.size(); i++) {
                this.registeredListeners.get(i).execute(this.packet);
            }

            if (this.packet.isWriteCanceled() || !this.isValid(this.packet)) {
                this.packet.setWriteCanceled(true);
            } else {
                if (this.packet.isReadOnly()) {
                    buffer.rewind();
                } else {
                    buffer.clear();
                    this.serialize(buffer, this.packet);
                    buffer.flip();
                }
            }

            // The provided buffer is ready to be read from at this point by the caller of this method.
            return this.packet;

        } catch (Exception exception) {
            throw new RuntimeException("An error occurred while processing the PacketType." + packetType.name() + ": " + this.packet.toString(), exception);
        }
    }

    @Override
    public void serializePacket(Packet packet, PacketByteBuffer buffer) {
        if (packet.isReadOnly()) {
            throw new UnsupportedOperationException("Read only packets do not support being serialized");
        }
        if (!(this.packet.getClass().isInstance(packet))) {
            throw new ClassCastException("Provided Packet Object is not of correct type for this handler");
        }

        this.serialize(buffer, (T) packet);
    }


    /// Read in the packet and set the fields in the UpdateTime Packet object. ReplayMod's Header should be read in and set within the packet before reading the data
    public abstract void deserialize(PacketReadBuffer buffer, T packet);

    /// Write out the packet from the fields in the UpdateTime Packet object. ReplayMod's Header should be written out before writing the data.
    /// Should return true if successful. Or false if it cannot be serialized (which will cancel write out of packet)
    public abstract void serialize(PacketWriteBuffer buffer, T packet);

    /// Returns true by default. If a packet's state could be such that it would not be possible or needed to write it out,
    /// override this method and perform checks so an attempt to serialize the packet isn't made when it shouldn't.
    public boolean isValid(T packet) {
        return true;
    }

    public boolean isPacketValid(Packet packet) {
        if (!packet.getClass().isInstance(this.packet)) {
            return false;
        }
        return this.isValid((T) packet);
    }


    /// Registers applicable listeners to this packet processor.
    /// Any listeners provided that are not applicable to this packet processor are ignored.
    @Override
    public void registerListeners(PacketListener... listeners) {
        for (int i = 0; i < listeners.length; i++) {
            try {
                this.registerListener(listeners[i]);
            } catch (Throwable throwable) {
                Log.severe("Issued occur while attempting to register a PacketListener:", throwable);
            }
        }
        Collections.sort(this.registeredListeners);
    }

    private void registerListener(PacketListener listener) throws Exception {
        if (this.alreadyRegisteredListeners.contains(listener)) {
            return;
        }

        Class<?> listenerClass = listener.getClass();
        MethodHandles.Lookup lookup = MethodHandles.lookup();

        for (java.lang.reflect.Method reflectMethod : listenerClass.getDeclaredMethods()) {

            // Find methods with the PacketHandler annotation.
            PacketHandler handlerAnnotation = reflectMethod.getAnnotation(PacketHandler.class);
            if (handlerAnnotation == null) {
                continue;
            }

            Class<?> parameterType = reflectMethod.getParameterTypes()[0];
            if (reflectMethod.getParameterCount() != 1 || !Packet.class.isAssignableFrom(parameterType)) {

                continue;
            }

            if (!parameterType.isInstance(this.packet)) {

                continue;
            }

            try {
                reflectMethod.setAccessible(true);
                MethodHandle targetMethodHandle = lookup.unreflect(reflectMethod);

                MethodType interfaceType = MethodType.methodType(void.class, Object.class, Object.class);
                MethodType actualType = MethodType.methodType(void.class, listenerClass, parameterType);

                CallSite callSite = LambdaMetafactory.metafactory(
                        lookup, "accept", MethodType.methodType(BiConsumer.class),
                        interfaceType, targetMethodHandle, actualType
                );

                @SuppressWarnings("unchecked")
                BiConsumer<PacketListener, Packet> executor = (BiConsumer<PacketListener, Packet>) callSite.getTarget().invokeExact();

                // Read values from the annotation properties
                PacketPriority priority = handlerAnnotation.priority();
                PacketType.Play[] limit = handlerAnnotation.limit();
                boolean ignoreCancelled = handlerAnnotation.ignoreCancelled();

                this.registeredListeners.add(new RegisteredPacketListener(listener, executor, priority, limit, ignoreCancelled));

            } catch (Throwable throwable) {
                throw new Exception("Failed to link packet handler: " + reflectMethod.getName(), throwable);
            }
        }
        this.alreadyRegisteredListeners.add(listener);
    }

    @Override
    public int listenersRegistered() {
        return this.registeredListeners.size();
    }

}
