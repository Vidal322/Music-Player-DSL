package pt.up.fe.els2025.semanticModel.dto;


import java.util.ArrayList;
import java.util.List;


public class SequenceDto {
    public int bpm;
    public TimeSignatureDto timeSignatureDto;
    public List<TrackDto> tracks =  new ArrayList<>();
}
