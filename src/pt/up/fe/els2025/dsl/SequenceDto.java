package pt.up.fe.els2025.dsl;


import java.util.ArrayList;
import java.util.List;


public class SequenceDto {
    public int ticksPerQuarterNote;
    public int bpm;
    public TimeSignature timeSignature;
    public List<TrackDto> tracks =  new ArrayList<>();
}
