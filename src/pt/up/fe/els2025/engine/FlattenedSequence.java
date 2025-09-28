package pt.up.fe.els2025.engine;

import pt.up.fe.els2025.dsl.TimeSignature;

import java.util.List;

public class FlattenedSequence {
    public int bpm;
    public int ticksPerQuarterNote;
    public TimeSignature timeSignature;
    public List<FlattenedTrack> tracks;
}
