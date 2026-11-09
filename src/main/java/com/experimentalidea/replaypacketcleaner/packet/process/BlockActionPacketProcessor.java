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
import com.experimentalidea.replaypacketcleaner.packet.BlockActionPacket;
import com.experimentalidea.replaypacketcleaner.protocol.Block;
import com.experimentalidea.replaypacketcleaner.protocol.Protocol;
import com.experimentalidea.replaypacketcleaner.protocol.Version;

public abstract class BlockActionPacketProcessor extends MonoPacketProcessor<BlockActionPacket> {

    private BlockActionPacketProcessor(Protocol protocol) {
        super(new BlockActionPacket());
        this.protocol = protocol;
    }

    protected final Protocol protocol;

    public static BlockActionPacketProcessor create(Protocol protocol) {
        int protocolVersion = protocol.getProtocolVersion();

        if (protocolVersion <= Version.MC_1_7_10) {
            return new BlockAction_Protocol_4(protocol);
        }

        return new BlockAction_Protocol_47(protocol, protocolVersion >= Version.MC_1_14_0 ? Position.Encoding.XZY : Position.Encoding.XYZ);
    }

    @Override
    public boolean isValid(BlockActionPacket packet) {
        Block block = packet.getBlockType();

        if (this.protocol.getBlockID(block) == -1) {
            return false;
        }

        switch (block) {
            case NOTE_BLOCK:
            case PISTON:
            case STICKY_PISTON:
            case CHEST:
            case TRAPPED_CHEST:
            case ENDER_CHEST:
            case SPAWNER:
            case END_GATEWAY:
            case SHULKER_BOX:
            case BLACK_SHULKER_BOX:
            case BLUE_SHULKER_BOX:
            case BROWN_SHULKER_BOX:
            case CYAN_SHULKER_BOX:
            case GRAY_SHULKER_BOX:
            case GREEN_SHULKER_BOX:
            case LIGHT_BLUE_SHULKER_BOX:
            case LIGHT_GRAY_SHULKER_BOX:
            case LIME_SHULKER_BOX:
            case MAGENTA_SHULKER_BOX:
            case ORANGE_SHULKER_BOX:
            case PINK_SHULKER_BOX:
            case PURPLE_SHULKER_BOX:
            case RED_SHULKER_BOX:
            case WHITE_SHULKER_BOX:
            case YELLOW_SHULKER_BOX:
            case BELL:
            case DECORATED_POT:
                return true;

            default:
                return false;
        }
    }


    /**
     * For protocol versions 4 - 5 (1.7.2 - 1.7.10)
     * <p>
     * Block Action Packet Data:
     * <br>Field 0: X - Int
     * <br>Field 1: Y - Short
     * <br>Field 2: Z - Int
     * <br>Field 3: Byte 1 (Action ID) - Unsigned Byte
     * <br>Field 4: Byte 2 (Action Parameter) - Unsigned Byte
     * <br>Field 5: Block Type - VarInt
     */
    private static class BlockAction_Protocol_4 extends BlockActionPacketProcessor {

        private BlockAction_Protocol_4(Protocol protocol) {
            super(protocol);
        }

        @Override
        public void deserialize(PacketReadBuffer buffer, BlockActionPacket packet) {
            packet.setPositionX(buffer.getInt());
            packet.setPositionY(buffer.getShort());
            packet.setPositionZ(buffer.getInt());
            packet.setActionIDByte(buffer.getUnsignedByte());
            packet.setActionParameterByte(buffer.getUnsignedByte());
            packet.setBlockType(this.protocol.getBlock(buffer.getVarInt()));
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, BlockActionPacket packet) {
            buffer.putInt(packet.getPositionX());
            buffer.putShort((short) packet.getPositionY());
            buffer.putInt(packet.getPositionZ());
            buffer.putUnsignedByte(packet.getActionIDByte());
            buffer.putUnsignedByte(packet.getActionParameterByte());
            buffer.putVarInt(this.protocol.getBlockID(packet.getBlockType()));
        }
    }

    /**
     * For protocol versions 47+ (1.8+)
     * <p>
     * Block Action Packet Data:
     * <br>Field 0: Location - Position (encoded in 8 bytes)
     * <br>Field 1: Byte 1 (Action ID) - Unsigned Byte
     * <br>Field 2: Byte 2 (Action Parameter) - Unsigned Byte
     * <br>Field 3: Block Type - VarInt
     */
    private static class BlockAction_Protocol_47 extends BlockActionPacketProcessor {

        private BlockAction_Protocol_47(Protocol protocol, Position.Encoding positionEncoding) {
            super(protocol);
            this.positionEncoding = positionEncoding;
        }

        private final Position.Encoding positionEncoding;

        @Override
        public void deserialize(PacketReadBuffer buffer, BlockActionPacket packet) {
            buffer.getPosition(this.positionEncoding, packet);
            packet.setActionIDByte(buffer.getUnsignedByte());
            packet.setActionParameterByte(buffer.getUnsignedByte());
            packet.setBlockType(this.protocol.getBlock(buffer.getVarInt()));
        }

        @Override
        public void serialize(PacketWriteBuffer buffer, BlockActionPacket packet) {
            buffer.putPosition(packet, this.positionEncoding);
            buffer.putUnsignedByte(packet.getActionIDByte());
            buffer.putUnsignedByte(packet.getActionParameterByte());
            buffer.putVarInt(this.protocol.getBlockID(packet.getBlockType()));
        }
    }

}
