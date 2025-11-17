package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.EventDto;

public interface MusicalEventBuilder<T extends MusicalEventBuilder<T>> extends Builder<EventDto> {
    /** Set duration in beats (quarters). */
    T beats(double beats);

    /** Optional: set explicit start (beats from start of measure).*/
    T at(double startBeat);

    /** Finalize the event and return to the measure chain. */
    MeasureBuilder add();

    @Override
    EventDto build();

}