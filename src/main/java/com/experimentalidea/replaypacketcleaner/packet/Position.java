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

public interface Position {

    public int getPositionX();

    public void setPositionX(int x);

    public int getPositionY();

    public void setPositionY(int y);

    public int getPositionZ();

    public void setPositionZ(int z);


    /// Position is typically implemented by the class representing the packet in question,
    /// but in some cases we may just want a standalone object to hold the xyz position from a packet.
    public class PositionHolder implements Position {

        public PositionHolder(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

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


    public enum Encoding {
        /// Encoding used for protocol version 477 (1.14) and onward.
        XZY,

        /// Encoding used for protocol versions 404 (1.13.2) and prior.
        XYZ
    }
}
