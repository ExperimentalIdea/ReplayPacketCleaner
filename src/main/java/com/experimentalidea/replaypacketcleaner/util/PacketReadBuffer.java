package com.experimentalidea.replaypacketcleaner.util;

import com.experimentalidea.replaypacketcleaner.packet.Location;
import com.experimentalidea.replaypacketcleaner.packet.Position;
import com.experimentalidea.replaypacketcleaner.packet.Velocity;

public interface PacketReadBuffer {


    public int remaining();

    public void skip(int numberOfBytes);


    public boolean getBoolean();

    public int getUnsignedByte();

    public byte getByte();

    public short getShort();

    public int getInt();

    public int getVarInt();

    public long getLong();

    public long getVarLong();

    public float getFloat();

    public double getDouble();

    public String getString();


    public Position getPosition(Position.Encoding positionEncoding, Position target);

    public Location getLocation(Location target);

    public Velocity getVelocity(Velocity target);

    public Velocity getLpVec3(Velocity target);





}
