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
import com.experimentalidea.replaypacketcleaner.packet.UnimplementedPacket;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketHandler;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketListener;
import com.experimentalidea.replaypacketcleaner.packet.listener.PacketPriority;
import com.experimentalidea.replaypacketcleaner.packet.listener.RegisteredPacketListener;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.lang.invoke.*;
import java.util.*;
import java.util.function.BiConsumer;

public abstract class DynamicPacketProcessor<T extends Packet, E extends Packet> implements PacketProcessor {

    public DynamicPacketProcessor(T packetOne, E packetTwo) {
        this.packetOne = packetOne;
        this.packetTwo = packetTwo;
    }

    protected final T packetOne;
    protected final E packetTwo;

    private final List<RegisteredPacketListener> registeredListenersOne = new ArrayList<>();
    private final List<RegisteredPacketListener> registeredListenersTwo = new ArrayList<>();
    private final List<PacketListener> alreadyRegisteredListeners = new ArrayList<>();


    // Size is not passed through as the buffer provides the number of bytes this packet's data is.
    @Override
    public Packet processPacket(long packetIndex, int timestamp, PacketType.Play packetType, PacketByteBuffer buffer) {
        // prepare basic info
        this.packetOne.setWriteCanceled(false);
        this.packetOne.setPacketIndex(packetIndex);
        this.packetOne.setTimestamp(timestamp);
        this.packetOne.setPacketType(packetType);

        this.packetTwo.setWriteCanceled(false);
        this.packetTwo.setPacketIndex(packetIndex);
        this.packetTwo.setTimestamp(timestamp);
        this.packetTwo.setPacketType(packetType);

        try {
            // Buffer is already in a ready to read state here!
            Packet packet = this.deserialize(buffer, this.packetOne, this.packetTwo);
            // Packet object returned will always be one of the two provided packet options

            // Check to catch if the freshly deserialize packet is in an "invalid state".
            // This exception being thrown here indicates an issue with how RPC deserialize and/or validates the packet.
            if (!this.isValid((packet == this.packetOne) ? this.packetOne : null, (packet == this.packetTwo) ? this.packetTwo : null)) {
                throw new IllegalStateException("Freshly deserialize packet is in an\"invalid state\". Packet: " + packet.toString());
            }

            // Process listeners (Only process the current listeners depending on which packet object was returned by )
            List<RegisteredPacketListener> registeredListeners = (packet == this.packetOne) ? this.registeredListenersOne : this.registeredListenersTwo;
            for (int i = 0; i < registeredListeners.size(); i++) {
                registeredListeners.get(i).execute(packet);
            }

            if (packet.isWriteCanceled() || !this.isValid((packet == this.packetOne) ? this.packetOne : null, (packet == this.packetTwo) ? this.packetTwo : null)) {
                packet.setWriteCanceled(true);
            } else {
                if (packet.isReadOnly()) {
                    buffer.rewind();
                } else {
                    buffer.clear();
                    this.serialize(buffer, (packet == this.packetOne) ? this.packetOne : null, (packet == this.packetTwo) ? this.packetTwo : null);
                    buffer.flip();
                }
            }

            // The provided buffer is ready to be read from at this point by the caller of this method.
            return packet;

        } catch (Exception exception) {
            throw new RuntimeException("An error occurred while processing the PacketType." + packetType.name() + "One of two following packet objects involved: " + this.packetOne.toString() + ",  " + this.packetTwo.toString(), exception);
        }
    }

    @Override
    public void serializePacket(Packet packet, PacketByteBuffer buffer) {
        if (packet instanceof UnimplementedPacket) {
            throw new UnsupportedOperationException("Unimplemented Packets cannot be serialized as they contain no data.");
        }

        if (this.packetOne.getClass().isInstance(packet)) {
            this.serialize(buffer, (T) packet, null);
            return;
        }

        if (this.packetTwo.getClass().isInstance(packet)) {
            this.serialize(buffer, null, (E) packet);
            return;
        }

        throw new ClassCastException("Provided Packet Object is not of correct type for this handler");

    }


    /// Read in the packet and set the fields in the UpdateTime Packet object. ReplayMod's Header should be read in and set within the packet before reading the data
    /// Returns the packet object that was chosen.
    public abstract Packet deserialize(PacketReadBuffer buffer, T packetOne, E packetTwo);

    /// Write out the packet from the fields in the UpdateTime Packet object. ReplayMod's Header should be written out before writing the data.
    /// Should return true if successful. Or false if it cannot be serialized (which will cancel write out of packet)
    /// Only one of the packet objects will be present, the other will be null.
    public abstract void serialize(PacketWriteBuffer buffer, T packetOne, E packetTwo);

    /// Returns true by default. If a packet's state could be such that it would not be possible or needed to write it out,
    /// override this method and perform checks so an attempt to serialize the packet isn't made when it shouldn't.
    /// Only one of the provided packet objects will be present, the other will be null.
    public boolean isValid(T packetOne, E packetTwo) {
        return true;
    }

    public boolean isPacketValid(Packet packet) {
        if (packet.getClass().isInstance(this.packetOne)) {
            return this.isValid((T) packet, null);
        }
        if (packet.getClass().isInstance(this.packetTwo)) {
            return this.isValid(null, (E) packet);
        }
        return false;
    }


    /// Registers applicable listeners to this packet processor.
    /// Any listeners provided that are not applicable to this packet processor are ignored.
    @Override
    public void registerListeners(PacketListener... listeners) {
        for (int i = 1; i < listeners.length; i++) {
            try {
                this.registerListener(listeners[i]);
            } catch (Throwable throwable) {
                Log.severe("Issued occur while attempting to register a PacketListener:", throwable);
            }
        }
        Collections.sort(this.registeredListenersOne);
        Collections.sort(this.registeredListenersTwo);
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

            if (!parameterType.isInstance(this.packetOne) || !parameterType.isInstance(this.packetTwo)) {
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

                RegisteredPacketListener registeredPacketListener = new RegisteredPacketListener(listener, executor, priority, limit, ignoreCancelled);
                if (parameterType.isInstance(this.packetOne)) {
                    this.registeredListenersOne.add(registeredPacketListener);
                } else {
                    this.registeredListenersTwo.add(registeredPacketListener);
                }

            } catch (Throwable throwable) {
                throw new Exception("Failed to link packet handler: " + reflectMethod.getName(), throwable);
            }
        }
        this.alreadyRegisteredListeners.add(listener);
    }

    @Override
    public int listenersRegistered() {
        return this.registeredListenersOne.size() + this.registeredListenersTwo.size();
    }

}
