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

import com.experimentalidea.replaypacketcleaner.util.PacketReadBuffer;
import com.experimentalidea.replaypacketcleaner.util.PacketWriteBuffer;
import com.experimentalidea.replaypacketcleaner.packet.Position;
import com.experimentalidea.replaypacketcleaner.packet.SpawnEntityPacket;
import com.experimentalidea.replaypacketcleaner.protocol.EntityType;
import com.experimentalidea.replaypacketcleaner.protocol.Protocol;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

import java.util.UUID;

public abstract class SpawnEntityPacketProcessor extends MonoPacketProcessor<SpawnEntityPacket> {

    private SpawnEntityPacketProcessor(Protocol protocol) {
        super(new SpawnEntityPacket());
        this.protocol = protocol;

        int protocolVersion = this.protocol.getProtocolVersion();

        this.spawnExperienceOrbProtocol = new SpawnExperienceOrb_Protocol_4();
        this.spawnPlayerProtocol = createSpawnPlayerProtocol(protocolVersion);
        this.spawnLivingEntityProtocol = createSpawnLivingEntityProtocol(protocol);
        this.spawnPaintingProtocol = createSpawnPaintingProtocol(protocolVersion);
        this.spawnWeatherEntityProtocol = createSpawnWeatherEntityProtocol(protocolVersion);
    }

    protected final Protocol protocol;

    protected final SpawnExperienceOrb_Protocol_4 spawnExperienceOrbProtocol;
    protected final SpawnPlayer_Protocol spawnPlayerProtocol;
    protected final SpawnLivingEntity_Protocol spawnLivingEntityProtocol;
    protected final SpawnPainting_Protocol spawnPaintingProtocol;
    protected final SpawnWeatherEntity_Protocol spawnWeatherEntityProtocol;

    public static SpawnEntityPacketProcessor create(Protocol protocol) {
        int protocolVersion = protocol.getProtocolVersion();

        if (protocolVersion <= Version.MC_1_7_10) {
            return new SpawnEntity_Protocol_4(protocol);
        }
        if (protocolVersion <= Version.MC_1_8_9) {
            return new SpawnEntity_Protocol_47(protocol);
        }
        if (protocolVersion <= Version.MC_1_13_2) {
            return new SpawnEntity_Protocol_107(protocol);
        }
        if (protocolVersion <= Version.MC_1_18_2) {
            return new SpawnEntity_Protocol_477(protocol);
        }
        if (protocolVersion <= Version.MC_1_21_8) {
            return new SpawnEntity_Protocol_759(protocol);
        }

        return new SpawnEntity_Protocol_773(protocol);
    }

    // TODO: Look into Spawn Entity/Spawn Object Data field. It may be helpful in older versions for getting the extract type of Minecart used.
    //  Will require looking into via the old wiki.vg archive, as the historical pages on the Minecraft Wiki have broken links.
    //  The data field in the SpawnEntityPacket object may need to change in the future to something not protocol specific.
    //  As an example, in older versions the data field for Item Frames appears to of changed when the feature to place them on the ceiling and floor was added.

    /**
     * For protocol versions 4 - 5 (1.7.2 - 1.7.10)
     * <p>
     * Spawn Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity Type - Byte
     * <br>Field 2: Location X - Int
     * <br>Field 3: Location Y - Int
     * <br>Field 4: Location Z - Int
     * <br>Field 5: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 6: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Data - Int
     * <p>
     * <br>Field 7 Data meaning is dependent on type of entity.
     */
    private static class SpawnEntity_Protocol_4 extends SpawnEntityPacketProcessor {

        private SpawnEntity_Protocol_4(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            switch (packet.getPacketType()) {
                case SPAWN_ENTITY -> {
                    packet.setEntityID(buffer.getVarInt());
                    packet.setEntityType(this.protocol.getEntityType(buffer.getByte()));
                    packet.setLocationX(buffer.getInt());
                    packet.setLocationY(buffer.getInt());
                    packet.setLocationZ(buffer.getInt());
                    packet.setPitchAngle(buffer.getByte());
                    byte yaw = buffer.getByte();
                    packet.setYawAngle(yaw);
                    packet.setData(buffer.getInt());

                    // Set all other values held by SpawnEntityPacket object.
                    packet.setUUID(SpawnEntityPacket.NILL_UUID);
                    packet.setHeadYawAngle(yaw);
                    packet.setVelocityX(0);
                    packet.setVelocityY(0);
                    packet.setVelocityZ(0);
                }
                case SPAWN_EXPERIENCE_ORB -> this.spawnExperienceOrbProtocol.deserialize(buffer, packet);

                case SPAWN_PLAYER -> this.spawnPlayerProtocol.deserialize(buffer, packet);

                case SPAWN_LIVING_ENTITY -> this.spawnLivingEntityProtocol.deserialize(buffer, packet);

                case SPAWN_PAINTING -> this.spawnPaintingProtocol.deserialize(buffer, packet);

                case SPAWN_WEATHER_ENTITY -> this.spawnWeatherEntityProtocol.deserialize(buffer, packet);

                default -> throw new IllegalStateException("Packet type not supported for the SpawnEntityPacket.");
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SpawnEntityPacket packet) {
            // Nothing to implement. Read only.
        }
    }

    /**
     * For protocol versions 47 (1.8 - 1.8.9)
     * <p>
     * Spawn Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity Type - Byte
     * <br>Field 2: Location X - Int
     * <br>Field 3: Location Y - Int
     * <br>Field 4: Location Z - Int
     * <br>Field 5: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 6: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Data - Int
     * <br>Field 8: Velocity X - Optional Short (Only present if data is != 0)
     * <br>Field 9: Velocity Y - Optional Short (Only present if data is != 0)
     * <br>Field 10: Velocity Z - Optional Short (Only present if data is != 0)
     * <p>
     * <br>Field 7 Data meaning is dependent on type of entity.
     */
    private static class SpawnEntity_Protocol_47 extends SpawnEntityPacketProcessor {

        private SpawnEntity_Protocol_47(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            switch (packet.getPacketType()) {
                case SPAWN_ENTITY -> {
                    packet.setEntityID(buffer.getVarInt());
                    packet.setEntityType(this.protocol.getEntityType(buffer.getByte()));
                    packet.setLocationX(buffer.getInt());
                    packet.setLocationY(buffer.getInt());
                    packet.setLocationZ(buffer.getInt());
                    packet.setPitchAngle(buffer.getByte());
                    byte yaw = buffer.getByte();
                    packet.setYawAngle(yaw);
                    int data = buffer.getInt();
                    packet.setData(data);
                    if (data != 0) {
                        buffer.getVelocity(packet);
                    } else {
                        packet.setVelocityX(0);
                        packet.setVelocityY(0);
                        packet.setVelocityZ(0);
                    }

                    // Set all other values held by SpawnEntityPacket object.
                    packet.setUUID(SpawnEntityPacket.NILL_UUID);
                    packet.setHeadYawAngle(yaw);
                }
                case SPAWN_EXPERIENCE_ORB -> this.spawnExperienceOrbProtocol.deserialize(buffer, packet);

                case SPAWN_PLAYER -> this.spawnPlayerProtocol.deserialize(buffer, packet);

                case SPAWN_LIVING_ENTITY -> this.spawnLivingEntityProtocol.deserialize(buffer, packet);

                case SPAWN_PAINTING -> this.spawnPaintingProtocol.deserialize(buffer, packet);

                case SPAWN_WEATHER_ENTITY -> this.spawnWeatherEntityProtocol.deserialize(buffer, packet);

                default -> throw new IllegalStateException("Packet type not supported for the SpawnEntityPacket.");
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SpawnEntityPacket packet) {
            // Nothing to implement. Read only.
        }
    }

    /**
     * For protocol versions 107 - 404 (1.9 - 1.13.2)
     * <p>
     * Spawn Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Entity Type - Byte
     * <br>Field 3: Location X - Double
     * <br>Field 4: Location Y - Double
     * <br>Field 5: Location Z - Double
     * <br>Field 6: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Data - Int
     * <br>Field 9: Velocity X - Short
     * <br>Field 10: Velocity Y - Short
     * <br>Field 11: Velocity Z - Short
     * <p>
     * <br>Field 8 Data meaning is dependent on type of entity.
     */
    private static class SpawnEntity_Protocol_107 extends SpawnEntityPacketProcessor {

        private SpawnEntity_Protocol_107(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            switch (packet.getPacketType()) {
                case SPAWN_ENTITY -> {
                    packet.setEntityID(buffer.getVarInt());
                    packet.setUUID(buffer.getLong(), buffer.getLong());
                    packet.setEntityType(this.protocol.getEntityType(buffer.getByte()));
                    buffer.getLocation(packet);
                    packet.setPitchAngle(buffer.getByte());
                    byte yaw = buffer.getByte();
                    packet.setYawAngle(yaw);
                    packet.setData(buffer.getInt());
                    buffer.getVelocity(packet);

                    // Set all other values held by SpawnEntityPacket object.
                    packet.setHeadYawAngle(yaw);
                }
                case SPAWN_EXPERIENCE_ORB -> this.spawnExperienceOrbProtocol.deserialize(buffer, packet);

                case SPAWN_PLAYER -> this.spawnPlayerProtocol.deserialize(buffer, packet);

                case SPAWN_LIVING_ENTITY -> this.spawnLivingEntityProtocol.deserialize(buffer, packet);

                case SPAWN_PAINTING -> this.spawnPaintingProtocol.deserialize(buffer, packet);

                case SPAWN_WEATHER_ENTITY -> this.spawnWeatherEntityProtocol.deserialize(buffer, packet);

                default -> throw new IllegalStateException("Packet type not supported for the SpawnEntityPacket.");
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SpawnEntityPacket packet) {
            // Nothing to implement. Read only.
        }
    }

    /**
     * For protocol versions 477 - 758 (1.14 - 1.18.2)
     * <p>
     * Spawn Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Entity Type - VarInt
     * <br>Field 3: Location X - Double
     * <br>Field 4: Location Y - Double
     * <br>Field 5: Location Z - Double
     * <br>Field 6: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Data - Int
     * <br>Field 9: Velocity X - Short
     * <br>Field 10: Velocity Y - Short
     * <br>Field 11: Velocity Z - Short
     * <p>
     * <br>Field 8 Data meaning is dependent on type of entity.
     */
    private static class SpawnEntity_Protocol_477 extends SpawnEntityPacketProcessor {

        private SpawnEntity_Protocol_477(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            switch (packet.getPacketType()) {
                case SPAWN_ENTITY -> {
                    packet.setEntityID(buffer.getVarInt());
                    packet.setUUID(buffer.getLong(), buffer.getLong());
                    packet.setEntityType(this.protocol.getEntityType(buffer.getVarInt()));
                    buffer.getLocation(packet);
                    packet.setPitchAngle(buffer.getByte());
                    byte yaw = buffer.getByte();
                    packet.setYawAngle(yaw);
                    packet.setData(buffer.getInt());
                    buffer.getVelocity(packet);

                    // Set all other values held by SpawnEntityPacket object.
                    packet.setHeadYawAngle(yaw);
                }
                case SPAWN_EXPERIENCE_ORB -> this.spawnExperienceOrbProtocol.deserialize(buffer, packet);

                case SPAWN_PLAYER -> this.spawnPlayerProtocol.deserialize(buffer, packet);

                case SPAWN_LIVING_ENTITY -> this.spawnLivingEntityProtocol.deserialize(buffer, packet);

                case SPAWN_PAINTING -> this.spawnPaintingProtocol.deserialize(buffer, packet);

                case SPAWN_WEATHER_ENTITY -> this.spawnWeatherEntityProtocol.deserialize(buffer, packet);

                default -> throw new IllegalStateException("Packet type not supported for the SpawnEntityPacket.");
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SpawnEntityPacket packet) {
            // Nothing to implement. Read only.
        }
    }

    /**
     * For protocol versions 759 - 772 (1.19 - 1.21.8)
     * <p>
     * Spawn Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Entity Type - VarInt
     * <br>Field 3: Location X - Double
     * <br>Field 4: Location Y - Double
     * <br>Field 5: Location Z - Double
     * <br>Field 6: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Head Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 9: Data - VarInt
     * <br>Field 10: Velocity X - Short
     * <br>Field 11: Velocity Y - Short
     * <br>Field 12: Velocity Z - Short
     * <p>
     * <br>Field 9 Data meaning is dependent on type of entity.
     */
    private static class SpawnEntity_Protocol_759 extends SpawnEntityPacketProcessor {

        private SpawnEntity_Protocol_759(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            switch (packet.getPacketType()) {
                case SPAWN_ENTITY -> {
                    packet.setEntityID(buffer.getVarInt());
                    packet.setUUID(buffer.getLong(), buffer.getLong());
                    packet.setEntityType(this.protocol.getEntityType(buffer.getVarInt()));
                    buffer.getLocation(packet);
                    packet.setPitchAngle(buffer.getByte());
                    packet.setYawAngle(buffer.getByte());
                    packet.setHeadYawAngle(buffer.getByte());
                    packet.setData(buffer.getVarInt());
                    buffer.getVelocity(packet);
                }
                case SPAWN_EXPERIENCE_ORB -> this.spawnExperienceOrbProtocol.deserialize(buffer, packet);

                case SPAWN_PLAYER -> this.spawnPlayerProtocol.deserialize(buffer, packet);

                default -> throw new IllegalStateException("Packet type not supported for the SpawnEntityPacket.");
            }
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SpawnEntityPacket packet) {
            // Nothing to implement. Read only.
        }
    }


    /**
     * For protocol versions 773+ (1.21.9)
     * <p>
     * Spawn Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Entity Type - VarInt
     * <br>Field 3: Location X - Double
     * <br>Field 4: Location Y - Double
     * <br>Field 5: Location Z - Double
     * <br>Field 6: Velocity - LpVec3 (length varies)
     * <br>Field 7: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 9: Head Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 10: Data - VarInt
     * <p>
     * <br>Field 10 Data meaning is dependent on type of entity:
     * <br>- Item Frame - Orientation: 0=Down, 1=Up, 2=North, 3=South, 4=West, 5=East
     * <br>- Painting - Orientation: 2=North, 3=South, 4=West, 5=East
     * <br>- Falling Block - Blockstate ID
     * <br>- Fishing Hook - Owner Entity ID
     * <br>- Projectile - Owner Entity ID
     * <br>- Warden - Pose: 1=Spawn in the emerging pose (any other value is silently ignored)
     * <br>For any other Entity Types the value of the Data field is assumed to be ignored.
     */
    private static class SpawnEntity_Protocol_773 extends SpawnEntityPacketProcessor {

        private SpawnEntity_Protocol_773(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            packet.setEntityType(this.protocol.getEntityType(buffer.getVarInt()));
            buffer.getLocation(packet);
            buffer.getLpVec3(packet);
            packet.setPitchAngle(buffer.getByte());
            packet.setYawAngle(buffer.getByte());
            packet.setHeadYawAngle(buffer.getByte());
            packet.setData(buffer.getVarInt());
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, SpawnEntityPacket packet) {
            // Nothing to implement. Read only.
        }
    }


    /**
     * For protocol versions 4 - 769 (1.7.2 - 1.21.4)
     * <p>
     * Spawn Experience Orb Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Location X - Double
     * <br>Field 2: Location Y - Double
     * <br>Field 3: Location Z - Double
     * <br>Field 4: Count - Short
     */
    protected static class SpawnExperienceOrb_Protocol_4 {

        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            buffer.getLocation(packet);
            // buffer.getShort(); // Ignoring count - Count would be provided by a Set Entity Metadata packet in versions 1.21.5+.

            // Set all other values held by SpawnEntityPacket object.
            packet.setUUID(SpawnEntityPacket.NILL_UUID);
            packet.setEntityType(EntityType.EXPERIENCE_ORB);
            packet.setPitchAngle((byte) 0);
            packet.setYawAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }


    protected static interface SpawnPlayer_Protocol {
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet);
    }

    protected static SpawnPlayer_Protocol createSpawnPlayerProtocol(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_7_2) {
            return new SpawnPlayer_Protocol_4();
        }
        if (protocolVersion == Version.MC_1_7_10) {
            return new SpawnPlayer_Protocol_5();
        }
        if (protocolVersion <= Version.MC_1_8_9) {
            return new SpawnPlayer_Protocol_47();
        }
        if (protocolVersion <= Version.MC_1_20_1) {
            return new SpawnPlayer_Protocol_107_And_573();
        }
        return null;
    }

    /**
     * For protocol version 4 (1.7.2 - 1.7.5)
     * <p>
     * Spawn Player Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Player UUID - String
     * <br>Field 2: Player Name - String
     * <br>Field 3: Location X - Int
     * <br>Field 4: Location Y - Int
     * <br>Field 5: Location Z - Int
     * <br>Field 6: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Current Item - Short
     * <br>Field 9: Entity Metadata - Varies
     */
    private static class SpawnPlayer_Protocol_4 implements SpawnPlayer_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(UUID.fromString(buffer.getString())); // Normally would try to avoid new allocations but there isn't really a simple way around that here.
            buffer.skip(buffer.getVarInt()); // Ignore player name
            packet.setLocationX(buffer.getInt());
            packet.setLocationY(buffer.getInt());
            packet.setLocationZ(buffer.getInt());
            byte yaw = buffer.getByte();
            packet.setYawAngle(yaw);
            packet.setPitchAngle(buffer.getByte());
            // Ignore the current item and entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PLAYER);
            packet.setHeadYawAngle(yaw);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    /**
     * For protocol version 5 (1.7.6 - 1.7.10)
     * <p>
     * Spawn Player Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Player UUID - String
     * <br>Field 2: Player Name - String
     * <br>Field 3: Data - Prefixed Array (VarInt)
     * <br>- Name - String (Prefixed length by VarInt)
     * <br>- Value - String (Prefixed length by VarInt)
     * <br>- Signature - String (Prefixed length by VarInt)
     * <br>Field 4: Location X - Int
     * <br>Field 5: Location Y - Int
     * <br>Field 6: Location Z - Int
     * <br>Field 7: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 9: Current Item - Short
     * <br>Field 10: Entity Metadata - Varies
     */
    private static class SpawnPlayer_Protocol_5 implements SpawnPlayer_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(UUID.fromString(buffer.getString())); // Normally would try to avoid new allocations but there isn't really a simple way around that here.
            buffer.skip(buffer.getVarInt()); // Ignore player name
            int dataCount = buffer.getVarInt(); // Ignore Data
            for (int i = 0; i < dataCount; i++) {
                buffer.skip(buffer.getVarInt()); // Ignore Data Name
                buffer.skip(buffer.getVarInt()); // Ignore Data Value
                buffer.skip(buffer.getVarInt()); // Ignore Data Signature
            }

            packet.setLocationX(buffer.getInt());
            packet.setLocationY(buffer.getInt());
            packet.setLocationZ(buffer.getInt());
            byte yaw = buffer.getByte();
            packet.setYawAngle(yaw);
            packet.setPitchAngle(buffer.getByte());
            // Ignore the current item and entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PLAYER);
            packet.setHeadYawAngle(yaw);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    /**
     * For protocol version 47 (1.8 - 1.8.9)
     * <p>
     * Spawn Player Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Location X - Int
     * <br>Field 3: Location Y - Int
     * <br>Field 4: Location Z - Int
     * <br>Field 5: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 6: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Current Item - Short
     * <br>Field 8: Entity Metadata - Varies
     */
    private static class SpawnPlayer_Protocol_47 implements SpawnPlayer_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            packet.setLocationX(buffer.getInt());
            packet.setLocationY(buffer.getInt());
            packet.setLocationZ(buffer.getInt());
            byte yaw = buffer.getByte();
            packet.setYawAngle(yaw);
            packet.setPitchAngle(buffer.getByte());
            // Ignore the current item and entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PLAYER);
            packet.setHeadYawAngle(yaw);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    /**
     * For protocol versions 107 - 498 (1.9 - 1.14.4) & 573 - 763 (1.15 - 1.20.1)
     * <p>
     * Spawn Player Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Location X - Double
     * <br>Field 3: Location Y - Double
     * <br>Field 4: Location Z - Double
     * <br>Field 5: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 6: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Entity Metadata - Varies (only present in versions 107 - 498)
     */
    private static class SpawnPlayer_Protocol_107_And_573 implements SpawnPlayer_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            buffer.getLocation(packet);
            byte yaw = buffer.getByte();
            packet.setYawAngle(yaw);
            packet.setPitchAngle(buffer.getByte());
            // For protocols prior to 573, we ignore the entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PLAYER);
            packet.setHeadYawAngle(yaw);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }


    protected static interface SpawnLivingEntity_Protocol {
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet);
    }

    protected static SpawnLivingEntity_Protocol createSpawnLivingEntityProtocol(Protocol protocol) {
        int protocolVersion = protocol.getProtocolVersion();

        if (protocolVersion <= Version.MC_1_8_9) {
            return new SpawnLivingEntity_Protocol_4(protocol);
        }
        if (protocolVersion <= Version.MC_1_10_2) {
            return new SpawnLivingEntity_Protocol_107(protocol);
        }
        if (protocolVersion <= Version.MC_1_18_2) {
            return new SpawnLivingEntity_Protocol_315_And_573(protocol);
        }
        return null;
    }

    /**
     * For protocol versions 4 - 47 (1.7.2 - 1.8.9)
     * <p>
     * Spawn Living Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity Type - Unsigned Byte
     * <br>Field 2: Location X - Int
     * <br>Field 3: Location Y - Int
     * <br>Field 4: Location Z - Int
     * <br>Field 5: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 6: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Head Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Velocity X - Short
     * <br>Field 9: Velocity Y - Short
     * <br>Field 10: Velocity Z - Short
     * <br>Field 11: Entity Metadata - Varies
     */
    private static class SpawnLivingEntity_Protocol_4 implements SpawnLivingEntity_Protocol {

        private SpawnLivingEntity_Protocol_4(Protocol protocol) {
            this.protocol = protocol;
        }

        private final Protocol protocol;

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setEntityType(this.protocol.getEntityType(buffer.getUnsignedByte()));
            packet.setLocationX(buffer.getInt());
            packet.setLocationY(buffer.getInt());
            packet.setLocationZ(buffer.getInt());
            packet.setYawAngle(buffer.getByte());
            packet.setPitchAngle(buffer.getByte());
            packet.setHeadYawAngle(buffer.getByte());
            buffer.getVelocity(packet);
            // Ignore the entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setUUID(SpawnEntityPacket.NILL_UUID);
            packet.setData(0);
        }
    }

    /**
     * For protocol versions 107 - 210 (1.9 - 1.10.2)
     * <p>
     * Spawn Living Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Entity Type - Unsigned Byte
     * <br>Field 3: Location X - Double
     * <br>Field 4: Location Y - Double
     * <br>Field 5: Location Z - Double
     * <br>Field 6: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Head Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 9: Velocity X - Short
     * <br>Field 10: Velocity Y - Short
     * <br>Field 11: Velocity Z - Short
     * <br>Field 12: Entity Metadata - Varies
     */
    private static class SpawnLivingEntity_Protocol_107 implements SpawnLivingEntity_Protocol {

        private SpawnLivingEntity_Protocol_107(Protocol protocol) {
            this.protocol = protocol;
        }

        private final Protocol protocol;

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            packet.setEntityType(this.protocol.getEntityType(buffer.getUnsignedByte()));
            buffer.getLocation(packet);
            packet.setYawAngle(buffer.getByte());
            packet.setPitchAngle(buffer.getByte());
            packet.setHeadYawAngle(buffer.getByte());
            buffer.getVelocity(packet);
            // Ignore the entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setData(0);
        }
    }

    /**
     * For protocol versions 315 - 498 (1.11 - 1.14.4) & 573 - 758 (1.15 - 1.18.2)
     * <p>
     * Spawn Living Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Entity Type - VarInt
     * <br>Field 3: Location X - Double
     * <br>Field 4: Location Y - Double
     * <br>Field 5: Location Z - Double
     * <br>Field 6: Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 7: Pitch - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 8: Head Yaw - Angle (Byte - doesn't matter if unsigned or not)
     * <br>Field 9: Velocity X - Short
     * <br>Field 10: Velocity Y - Short
     * <br>Field 11: Velocity Z - Short
     * <br>Field 12: Entity Metadata - Varies (only present in versions 315 - 498)
     */
    private static class SpawnLivingEntity_Protocol_315_And_573 implements SpawnLivingEntity_Protocol {

        private SpawnLivingEntity_Protocol_315_And_573(Protocol protocol) {
            this.protocol = protocol;
        }

        private final Protocol protocol;

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            packet.setEntityType(this.protocol.getEntityType(buffer.getVarInt()));
            buffer.getLocation(packet);
            packet.setYawAngle(buffer.getByte());
            packet.setPitchAngle(buffer.getByte());
            packet.setHeadYawAngle(buffer.getByte());
            buffer.getVelocity(packet);
            // For protocols prior to 573, we ignore the entity metadata at the end.

            // Set all other values held by SpawnEntityPacket object.
            packet.setData(0);
        }
    }


    protected static interface SpawnPainting_Protocol {
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet);
    }

    protected static SpawnPainting_Protocol createSpawnPaintingProtocol(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_7_10) {
            return new SpawnPainting_Protocol_4();
        }
        if (protocolVersion <= Version.MC_1_8_9) {
            return new SpawnPainting_Protocol_47();
        }
        if (protocolVersion <= Version.MC_1_12_2) {
            return new SpawnPainting_Protocol_107();
        }
        if (protocolVersion <= Version.MC_1_18_2) {
            return new SpawnPainting_Protocol_393(protocolVersion);
        }
        return null;
    }

    private static byte convertDirectionToData(byte direction) {
        switch (direction) {
            case 0 -> direction = 3; // South
            case 1 -> direction = 4; // West
            // case 2 -> direction = 2; // North
            case 3 -> direction = 5; // East
        }
        return direction;
    }

    private static int convertDirectionToDataBeforeProtocol47(int direction) {
        switch (direction) {
            case 0 -> direction = 2; // North -z
            case 1 -> direction = 4; // West -x
            case 2 -> direction = 3; // South +z
            case 3 -> direction = 5; // East +x
        }
        return direction;
    }

    /**
     * For protocol versions 4 - 5 (1.7.2 - 1.7.10)
     * <p>
     * Spawn Painting Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Title (Painting Name) - String (max length 13)
     * <br>Field 2: Location X - Int
     * <br>Field 3: Location Y - Int
     * <br>Field 4: Location Z - Int
     * <br>Field 5: Direction - Int (0=North -Z, 1=West -x, 2=South +z, 3=East +x)
     */
    private static class SpawnPainting_Protocol_4 implements SpawnPainting_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            buffer.skip(buffer.remaining() - 16); // Ignore Title (skip over to the last 16 remaining bytes)
            packet.setLocationX(buffer.getInt());
            packet.setLocationY(buffer.getInt());
            packet.setLocationZ(buffer.getInt());
            packet.setData(convertDirectionToDataBeforeProtocol47(buffer.getInt()));

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PAINTING);
            packet.setUUID(SpawnEntityPacket.NILL_UUID);
            packet.setYawAngle((byte) 0);
            packet.setPitchAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    /**
     * For protocol versions 47 (1.8.9)
     * <p>
     * Spawn Painting Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Title (Painting Name) - String (max length 13)
     * <br>Field 2: Location - Position (8 bytes)
     * <br>Field 3: Direction - Unsigned Byte (0=South, 1=West, 2=North, 3=East)
     */
    private static class SpawnPainting_Protocol_47 implements SpawnPainting_Protocol {

        private final Position position = new Position.PositionHolder();

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            buffer.skip(buffer.remaining() - 9); // Ignore Title (skip over to the last 9 remaining bytes)
            buffer.getPosition(Position.Encoding.XYZ, this.position);
            packet.setLocationX(this.position.getPositionX());
            packet.setLocationY(this.position.getPositionY());
            packet.setLocationZ(this.position.getPositionZ());
            packet.setData(convertDirectionToData((byte) buffer.getUnsignedByte()));

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PAINTING);
            packet.setUUID(SpawnEntityPacket.NILL_UUID);
            packet.setYawAngle((byte) 0);
            packet.setPitchAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    /**
     * For protocol versions 107 - 340 (1.9 - 1.12.2)
     * <p>
     * Spawn Painting Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Title (Painting Name) - String (max length 13)
     * <br>Field 3: Location - Position (8 bytes)
     * <br>Field 4: Direction - Byte (0=South, 1=West, 2=North, 3=East)
     */
    private static class SpawnPainting_Protocol_107 implements SpawnPainting_Protocol {

        private final Position position = new Position.PositionHolder();

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            buffer.skip(buffer.remaining() - 9); // Ignore Title (skip over to the last 9 remaining bytes)
            buffer.getPosition(Position.Encoding.XYZ, this.position);
            packet.setLocationX(this.position.getPositionX());
            packet.setLocationY(this.position.getPositionY());
            packet.setLocationZ(this.position.getPositionZ());
            packet.setData(convertDirectionToData(buffer.getByte()));

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PAINTING);
            packet.setYawAngle((byte) 0);
            packet.setPitchAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    /**
     * For protocol versions 393 - 404 (1.13 - 1.13.2) & 477 - 758 (1.14 - 1.18.2)
     * <p>
     * Spawn Painting Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Entity UUID - UUID (16 bytes)
     * <br>Field 2: Motive (Painting ID) - VarInt
     * <br>Field 3: Location - Position (8 bytes)
     * <br>Field 4: Direction - Byte (0=South, 1=West, 2=North, 3=East)
     */
    private static class SpawnPainting_Protocol_393 implements SpawnPainting_Protocol {

        private SpawnPainting_Protocol_393(int protocolVersion) {
            this.positionEncoding = (protocolVersion <= Version.MC_1_13_2) ? Position.Encoding.XYZ : Position.Encoding.XZY;
        }

        private final Position.Encoding positionEncoding;
        private final Position position = new Position.PositionHolder();

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            packet.setUUID(buffer.getLong(), buffer.getLong());
            buffer.getVarInt(); // Ignore Motive
            buffer.getPosition(this.positionEncoding, this.position);
            packet.setLocationX(this.position.getPositionX());
            packet.setLocationY(this.position.getPositionY());
            packet.setLocationZ(this.position.getPositionZ());
            packet.setData(convertDirectionToData(buffer.getByte()));

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.PAINTING);
            packet.setYawAngle((byte) 0);
            packet.setPitchAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
        }
    }

    protected static interface SpawnWeatherEntity_Protocol {
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet);
    }

    protected static SpawnWeatherEntity_Protocol createSpawnWeatherEntityProtocol(int protocolVersion) {
        if (protocolVersion <= Version.MC_1_8_9) {
            return new SpawnWeatherEntity_Protocol_4();
        }
        if (protocolVersion <= Version.MC_1_15_2) {
            return new SpawnWeatherEntity_Protocol_107();
        }
        return null;
    }

    /**
     * For protocol versions 4 - 47 (1.7.2 - 1.8.9)
     * <p>
     * Spawn Weather Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Type - Byte (Always 1 for Lightning Bolt)
     * <br>Field 2: Location X - Int
     * <br>Field 3: Location Y - Int
     * <br>Field 4: Location Z - Int
     */
    private static class SpawnWeatherEntity_Protocol_4 implements SpawnWeatherEntity_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            buffer.skip(1); // Ignore Type - Always Lightning Bolt
            packet.setLocationX(buffer.getInt());
            packet.setLocationY(buffer.getInt());
            packet.setLocationY(buffer.getInt());

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.LIGHTNING_BOLT);
            packet.setUUID(SpawnEntityPacket.NILL_UUID);
            packet.setYawAngle((byte) 0);
            packet.setPitchAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
            packet.setData(0);
        }
    }

    /**
     * For protocol versions 107 - 578 (1.9 - 1.15.2)
     * <p>
     * Spawn Weather Entity Packet Data:
     * <br>Field 0: Entity ID - VarInt
     * <br>Field 1: Type - Byte (Always 1 for Lightning Bolt)
     * <br>Field 2: Location X - Double
     * <br>Field 3: Location Y - Double
     * <br>Field 4: Location Z - Double
     */
    private static class SpawnWeatherEntity_Protocol_107 implements SpawnWeatherEntity_Protocol {

        @Override
        public void deserialize(PacketReadBuffer buffer, SpawnEntityPacket packet) {
            packet.setEntityID(buffer.getVarInt());
            buffer.skip(1); // Ignore Type - Always Lightning Bolt
            buffer.getLocation(packet);

            // Set all other values held by SpawnEntityPacket object.
            packet.setEntityType(EntityType.LIGHTNING_BOLT);
            packet.setUUID(SpawnEntityPacket.NILL_UUID);
            packet.setYawAngle((byte) 0);
            packet.setPitchAngle((byte) 0);
            packet.setHeadYawAngle((byte) 0);
            packet.setVelocityX(0.0);
            packet.setVelocityY(0.0);
            packet.setVelocityZ(0.0);
            packet.setData(0);
        }
    }

}