package pt.up.fe.els2025.semanticModel.dto;

public record RestEventDto  (
    double start,
    double length
) implements EventDto {

    @Override
    public double getLength() {
        return length;
    }
    @Override
    public double getStart() {
        return start;
    }

    public RestEventDto withStart(double newStart) {
        return new RestEventDto(newStart, length);
    }

}
