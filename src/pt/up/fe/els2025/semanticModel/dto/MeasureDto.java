package pt.up.fe.els2025.semanticModel.dto;

import java.util.ArrayList;
import java.util.List;

public class MeasureDto {
    public RepeatDto repeat;
    public List<EventDto> events = new ArrayList<>();

    public MeasureDto(RepeatDto repeat, ArrayList<EventDto> events) {
        this.repeat = repeat;
        this.events = events;
    }

    public MeasureDto() {

    }
}
