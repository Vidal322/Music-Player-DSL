package pt.up.fe.els2025.dsl.dto;


import java.util.ArrayList;
import java.util.List;


public class SequenceDto {
    public int ticksPerQuarterNote;
    public int bpm;
    public TimeSignatureDto timeSignatureDto;
    public List<TrackDto> tracks =  new ArrayList<>();
}
