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

import com.experimentalidea.replaypacketcleaner.protocol.Block;
import com.experimentalidea.replaypacketcleaner.protocol.PacketType;

/// A representation of a Block Action Packet.
public class BlockActionPacket extends Packet implements Position {


    public BlockActionPacket(long packetIndex, int timestamp, int positionX, int positionY, int positionZ, int actionIDByte, int actionParameterByte, Block blockType) {
        super(packetIndex, timestamp, PacketType.Play.BLOCK_ACTION, false);
        this.positionX = positionX;
        this.positionY = positionY;
        this.positionZ = positionZ;

        this.setActionIDByte(actionIDByte);
        this.setActionParameterByte(actionParameterByte);

        this.blockType = blockType;
    }

    public BlockActionPacket() {
        this(-1, -1, 0, 0, 0, 0, 0, Block.UNDEFINED);
    }

    private int positionX, positionY, positionZ;
    private int actionIDByte;
    private int actionParameterByte;
    private Block blockType;


    @Override
    public int getPositionX() {
        return this.positionX;
    }

    @Override
    public void setPositionX(int x) {
        this.positionX = x;
    }

    @Override
    public int getPositionY() {
        return this.positionY;
    }

    @Override
    public void setPositionY(int y) {
        this.positionY = y;
    }

    @Override
    public int getPositionZ() {
        return this.positionZ;
    }

    @Override
    public void setPositionZ(int z) {
        this.positionZ = z;
    }


    public int getActionIDByte() {
        return this.actionIDByte;
    }

    public void setActionIDByte(int unsignedByte) throws IllegalArgumentException {
        if (unsignedByte < 0 || unsignedByte > 255) {
            throw new IllegalArgumentException("Provided number of \"" + unsignedByte + "\" is not within the range of an unsigned byte");
        }
        this.actionIDByte = unsignedByte;
    }

    public int getActionParameterByte() {
        return this.actionParameterByte;
    }

    public void setActionParameterByte(int unsignedByte) throws IllegalArgumentException {
        if (unsignedByte < 0 || unsignedByte > 255) {
            throw new IllegalArgumentException("Provided number of \"" + unsignedByte + "\" is not within the range of an unsigned byte");
        }
        this.actionParameterByte = unsignedByte;
    }


    public Block getBlockType() {
        return this.blockType;
    }

    // todo limit the block types that can be set to valid types only?
    public void setBlockType(Block blockType) {
        this.blockType = blockType;
    }


    @Override
    public String toString() {
        return "BlockActionPacket{" + super.toString() +
                ", positionX=" + this.positionX +
                ", positionY=" + this.positionY +
                ", positionZ=" + this.positionZ +
                ", actionIDByte=" + this.actionIDByte +
                ", actionParameterByte=" + this.actionParameterByte +
                ", blockType=" + this.blockType.name() +
                "}";
    }
}
