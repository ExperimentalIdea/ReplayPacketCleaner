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
 * Used to represent three 64-bit floating point numbers for the xyz location of an entity within the Minecraft world.
 * Implementations of this interface can be used with {@link PacketByteBuffer} to put/get the location in one method.
 * <p>
 * Typically implemented when need by classes extending {@link Packet}.
 *
 * @see LocationHolder
 */
public interface Location {

    /**
     * Gets the x location.
     *
     * @return The location x value.
     */
    public double getLocationX();

    /**
     * Sets the x location to the provided value.
     *
     * @param x The new location x value.
     */
    public void setLocationX(double x);

    /**
     * Gets the y location.
     *
     * @return The location y value.
     */
    public double getLocationY();

    /**
     * Sets the y location to the provided value.
     *
     * @param y The new location y value.
     */
    public void setLocationY(double y);

    /**
     * Gets the z location.
     *
     * @return The location z value.
     */
    public double getLocationZ();

    /**
     * Sets the z location to the provided value.
     *
     * @param z The new location z value.
     */
    public void setLocationZ(double z);


    /**
     * A standalone implementation of the {@link Location} interface.
     * <p>
     * Location is typically implemented by the class representing the packet in question,
     * but in some cases a standalone object to hold the xyz location values may be useful.
     */
    public class LocationHolder implements Location {

        /**
         * Creates a new LocationHolder with the provided xyz values.
         */
        public LocationHolder(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /**
         * Creates a new LocationHolder with the default xyz values of 0.0.
         */
        public LocationHolder() {
            this(0.0, 0.0, 0.0);
        }

        private double x, y, z;

        @Override
        public double getLocationX() {
            return this.x;
        }

        @Override
        public void setLocationX(double x) {
            this.x = x;
        }

        @Override
        public double getLocationY() {
            return this.y;
        }

        @Override
        public void setLocationY(double y) {
            this.y = y;
        }

        @Override
        public double getLocationZ() {
            return this.z;
        }

        @Override
        public void setLocationZ(double z) {
            this.z = z;
        }
    }

}
