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

public interface Location {

    public double getLocationX();

    public void setLocationX(double x);

    public double getLocationY();

    public void setLocationY(double y);

    public double getLocationZ();

    public void setLocationZ(double z);

    /// Location is typically implemented by the class representing the packet in question,
    /// but in some cases we may just want a standalone object to hold the xyz location from a packet.
    public class LocationHolder implements Location {

        public LocationHolder(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public LocationHolder() {
            this(0, 0, 0);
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
