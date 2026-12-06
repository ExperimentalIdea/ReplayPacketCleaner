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
 * Used to represent three component vector for expressing an entity's velocity.
 * Implementations of this interface can be used with {@link PacketByteBuffer} to put/get the velocity in one method.
 * <p>
 * Typically implemented when need by classes extending {@link Packet}.
 *
 * @see VelocityHolder
 */
public interface Velocity {

    /**
     * Gets the x velocity.
     *
     * @return The velocity x value.
     */
    public double getVelocityX();

    /**
     * Sets the x velocity to the provided value.
     *
     * @param x The new velocity x value.
     */
    public void setVelocityX(double x);

    /**
     * Gets the y velocity.
     *
     * @return The velocity y value.
     */
    public double getVelocityY();

    /**
     * Sets the x velocity to the provided value.
     *
     * @param y The new velocity x value.
     */
    public void setVelocityY(double y);

    /**
     * Gets the z velocity.
     *
     * @return The velocity z value.
     */
    public double getVelocityZ();

    /**
     * Sets the z velocity to the provided value.
     *
     * @param z The new velocity z value.
     */
    public void setVelocityZ(double z);


    /**
     * A standalone implementation of the {@link Velocity} interface.
     * <p>
     * Velocity is typically implemented by the class representing the packet in question,
     * but in some cases a standalone object to hold the xyz velocity values may be useful.
     */
    public class VelocityHolder implements Velocity {

        /**
         * Creates a new VelocityHolder with the provided xyz values.
         */
        public VelocityHolder(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /**
         * Creates a new VelocityHolder with the default xyz values of 0.
         */
        public VelocityHolder() {
            this(0.0, 0.0, 0.0);
        }

        private double x, y, z;


        @Override
        public double getVelocityX() {
            return this.x;
        }

        @Override
        public void setVelocityX(double velocityX) {
            this.x = velocityX;
        }

        @Override
        public double getVelocityY() {
            return this.y;
        }

        @Override
        public void setVelocityY(double velocityY) {
            this.y = velocityY;
        }

        @Override
        public double getVelocityZ() {
            return this.z;
        }

        @Override
        public void setVelocityZ(double velocityZ) {
            this.z = velocityZ;
        }
    }

}