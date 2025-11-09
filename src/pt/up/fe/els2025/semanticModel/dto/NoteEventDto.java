package pt.up.fe.els2025.semanticModel.dto;

import java.util.List;

public class NoteEventDto implements EventDto {
    public Integer pitch;
    public List<Integer> pitches;
    public int velocity;
    public double start;
    public double length;
    public Boolean tieToNext;

    @Override
    public double getLength() {
        return length;
    }

    @Override
    public double getStart() {
        return start;
    }
}