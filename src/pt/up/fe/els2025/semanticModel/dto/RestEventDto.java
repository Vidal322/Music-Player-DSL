package pt.up.fe.els2025.semanticModel.dto;

public class RestEventDto implements EventDto {
    public double start;
    public double length;

    @Override
    public double getLength() {
        return length;
    }
    @Override
    public double getStart() {
        return start;
    }
}
