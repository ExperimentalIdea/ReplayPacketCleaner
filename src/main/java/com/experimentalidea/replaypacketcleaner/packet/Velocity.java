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

public interface Velocity {

    public double getVelocityX();

    public void setVelocityX(double velocityX);

    public double getVelocityY();

    public void setVelocityY(double velocityY);

    public double getVelocityZ();

    public void setVelocityZ(double velocityZ);


    /// Velocity is typically implemented by the class representing the packet in question,
    /// but in some cases we may just want a standalone object to hold the xyz velocity from a packet.
    public class VelocityHolder implements Velocity {

        public VelocityHolder(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public VelocityHolder() {
            this(0, 0, 0);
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