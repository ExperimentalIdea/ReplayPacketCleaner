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
package com.experimentalidea.replaypacketcleaner.packet;

import com.experimentalidea.replaypacketcleaner.util.PacketByteBuffer;

/**
 * Used to represent three 32-bit integers for the xyz location of a block within the Minecraft world.
 * Implementations of this interface can be used with {@link PacketByteBuffer} to put/get the position in one method.
 * <p>
 * Typically implemented when need by classes extending {@link Packet}.
 *
 * @see PositionHolder
 */
public interface Position {

    /**
     * Gets the x position.
     *
     * @return The position x value.
     */
    public int getPositionX();

    /**
     * Sets the x position to the provided value.
     *
     * @param x The new position x value.
     */
    public void setPositionX(int x);

    /**
     * Gets the y position.
     *
     * @return The position y value.
     */
    public int getPositionY();

    /**
     * Sets the y position to the provided value.
     *
     * @param y The new position y value.
     */
    public void setPositionY(int y);

    /**
     * Gets the z position.
     *
     * @return The position z value.
     */
    public int getPositionZ();

    /**
     * Sets the z position to the provided value.
     *
     * @param z The new position z value.
     */
    public void setPositionZ(int z);


    /**
     * A standalone implementation of the {@link Position} interface.
     * <p>
     * Position is typically implemented by the class representing the packet in question,
     * but in some cases a standalone object to hold the xyz position values may be useful.
     */
    public class PositionHolder implements Position {

        /**
         * Creates a new PositionHolder with the provided xyz values.
         */
        public PositionHolder(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /**
         * Creates a new PositionHolder with the default xyz values of 0.
         */
        public PositionHolder() {
            this(0, 0, 0);
        }

        private int x, y, z;

        @Override
        public int getPositionX() {
            return this.x;
        }

        @Override
        public void setPositionX(int x) {
            this.x = x;
        }

        @Override
        public int getPositionY() {
            return this.y;
        }

        @Override
        public void setPositionY(int y) {
            this.y = y;
        }

        @Override
        public int getPositionZ() {
            return this.z;
        }

        @Override
        public void setPositionZ(int z) {
            this.z = z;
        }

    }

    /**
     * A block position within a packet is typically encoded in one 8 bit long value.
     * 26 bits are used for x & z values, and 12 bits are used for y value.
     * The order the values are encoded in varies depending on the protocol version.
     */
    public enum Encoding {

        /// Encoding used for protocol version 477 (1.14) and onward.
        XZY,

        /// Encoding used for protocol versions 404 (1.13.2) and prior.
        XYZ
    }

}
