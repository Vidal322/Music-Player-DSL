package pt.up.fe.els2025.engine;

import pt.up.fe.els2025.semanticModel.dto.TimeSignatureDto;

import java.util.List;

public class FlattenedSequence {
    public int bpm;
    public int ticksPerQuarterNote;
    public TimeSignatureDto timeSignatureDto;
    public List<FlattenedTrack> tracks;
}
