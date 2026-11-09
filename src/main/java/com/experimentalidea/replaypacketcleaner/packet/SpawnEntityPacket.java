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

import com.experimentalidea.replaypacketcleaner.protocol.EntityType;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

import java.util.UUID;

/// A read-only representation of a Spawn Entity Packet. Currently, I don't see a need to do anything with this packet outside deleting it.
public class SpawnEntityPacket extends EntityPacket implements Location, Velocity {

    public SpawnEntityPacket(long packetIndex, int timestamp, int entityID, UUID uuid, EntityType entityType, double x, double y, double z, byte pitchAngle, byte yawAngle, byte headYawAngle, int data, double velocityX, double velocityY, double velocityZ) {
        super(packetIndex, timestamp, PacketType.Play.SPAWN_ENTITY, entityID, true);
        if (uuid == null) {
            throw new IllegalArgumentException("uuid cannot be null");
        }
        if (entityType == null) {
            throw new IllegalArgumentException("entityType cannot be null");
        }

        this.uuidMostSigBits = uuid.getMostSignificantBits();
        this.uuidLeastSigBits = uuid.getLeastSignificantBits();
        this.entityType = entityType;
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitchAngle = pitchAngle;
        this.yawAngle = yawAngle;
        this.headYawAngle = headYawAngle;
        this.data = data;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.velocityZ = velocityZ;
    }

    public SpawnEntityPacket() {
        this(-1L, -1, -1, NILL_UUID, EntityType.UNDEFINED, 0.0, 0.0, 0.0, (byte) 0, (byte) 0, (byte) 0, 0, 0.0, 0.0, 0.0);
    }

    public static final UUID NILL_UUID = new UUID(0L, 0L);

    // private UUID uuid = null;
    // Oping to not store the as the UUID object to avoid creating new UUID objects for every single entity in a replay when the UUID will typically be ignored by listeners anyway.
    private long uuidMostSigBits, uuidLeastSigBits;
    private EntityType entityType;
    private double x, y, z;
    private byte pitchAngle, yawAngle, headYawAngle;
    private int data;
    private double velocityX, velocityY, velocityZ;


    public UUID getUUID() {
        return new UUID(this.uuidMostSigBits, uuidLeastSigBits);
    }

    public void setUUID(UUID uuid) {
        this.uuidMostSigBits = uuid.getMostSignificantBits();
        this.uuidLeastSigBits = uuid.getLeastSignificantBits();
    }

    public void setUUID(long uuidMostSigBits, long uuidLeastSigBits) {
        this.uuidMostSigBits = uuidMostSigBits;
        this.uuidLeastSigBits = uuidLeastSigBits;
    }

    public EntityType getEntityType() {
        return this.entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public double getLocationX() {
        return this.x;
    }

    public void setLocationX(double x) {
        this.x = x;
    }

    public double getLocationY() {
        return this.y;
    }

    public void setLocationY(double y) {
        this.y = y;
    }

    public double getLocationZ() {
        return this.z;
    }

    public void setLocationZ(double z) {
        this.z = z;
    }

    public byte getPitchAngle() {
        return this.pitchAngle;
    }

    public void setPitchAngle(byte value) {
        this.pitchAngle = value;
    }

    public byte getYawAngle() {
        return this.yawAngle;
    }

    public void setYawAngle(byte value) {
        this.yawAngle = value;
    }

    public byte getHeadYawAngle() {
        return this.headYawAngle;
    }

    public void setHeadYawAngle(byte value) {
        this.headYawAngle = value;
    }

    public int getData() {
        return this.data;
    }

    public void setData(int data) {
        this.data = data;
    }

    @Override
    public double getVelocityX() {
        return this.velocityX;
    }

    @Override
    public void setVelocityX(double velocityX) {
        this.velocityX = velocityX;
    }

    @Override
    public double getVelocityY() {
        return this.velocityY;
    }

    @Override
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    @Override
    public double getVelocityZ() {
        return this.velocityZ;
    }

    @Override
    public void setVelocityZ(double velocityZ) {
        this.velocityZ = velocityZ;
    }


    @Override
    public String toString() {
        return "SpawnEntityPacket{" + super.toString() +
                ", uuid=" + new UUID(this.uuidMostSigBits, uuidLeastSigBits).toString() +
                ", entityType=" + this.entityType.name() +
                ", x=" + this.x +
                ", y=" + this.y +
                ", z=" + this.z +
                ", pitchAngle=" + this.pitchAngle +
                ", yawAngle=" + this.yawAngle +
                ", headYawAngle=" + this.headYawAngle +
                ", data=" + this.data +
                ", velocityX=" + this.velocityX +
                ", velocityY=" + this.velocityY +
                ", velocityZ=" + this.velocityZ +
                "}";
    }

}
