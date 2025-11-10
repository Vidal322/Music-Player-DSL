package pt.up.fe.els2025.semanticModel.dto;

public  interface EventDto {
    double getLength();
    double getStart();
    EventDto withStart(double newStart);
}
