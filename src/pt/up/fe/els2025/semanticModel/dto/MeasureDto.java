package pt.up.fe.els2025.semanticModel.dto;

import java.util.ArrayList;
import java.util.List;

public class MeasureDto {
    public RepeatDto repeat;
    public List<EventDto> events = new ArrayList<>();
    public int ending = 0;

    public MeasureDto(RepeatDto repeat, Integer ending, ArrayList<EventDto> events) {
        this.repeat = repeat;
        this.ending = ending;
        this.events = events;
    }

    public MeasureDto() {

    }
}
