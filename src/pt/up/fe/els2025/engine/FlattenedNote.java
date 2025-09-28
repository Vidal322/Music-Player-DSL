package pt.up.fe.els2025.engine;

public class FlattenedNote {
    public int channel;
    public int pitch;
    public int velocity;
    public long onTick;
    public long offTick;

    public FlattenedNote(int channel, int pitch, int velocity, long onTick, long offTick) {
        this.channel = channel;
        this.pitch = pitch;
        this.velocity = velocity;
        this.onTick = onTick;
        this.offTick = offTick;
    }
}

