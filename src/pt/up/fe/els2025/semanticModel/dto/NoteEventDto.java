package pt.up.fe.els2025.semanticModel.dto;

import java.util.List;

public record NoteEventDto(
        Integer pitch,
        List<Integer> pitches,
        int velocity,
        double start,
        double length,
        Boolean tieToNext
) implements EventDto {
    @Override
    public double getLength() {
        return this.length;
    }

    @Override
    public double getStart() {
        return this.start;
    }

    public NoteEventDto withStart(double newStart) {
        return new NoteEventDto(pitch, pitches, velocity, newStart, length, tieToNext);
    }
}


/*
    @Override
    public double getLength() {
        return length;
    }

    @Override
    public double getStart() {
        return start;
    }
}*/