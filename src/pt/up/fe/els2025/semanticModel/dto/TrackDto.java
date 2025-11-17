package pt.up.fe.els2025.semanticModel.dto;

import java.util.ArrayList;
import java.util.List;

public class TrackDto {
    public String instrument;
    public int channel;
    public int program;
    public List<MeasureDto> measures = new ArrayList<>();

    public TrackDto(String instrument, int channel, int program, List<MeasureDto> measures) {
        this.instrument = instrument;
        this.channel = channel;
        this.program = program;
        this.measures = measures;
    }

    public TrackDto() {

    }
}

