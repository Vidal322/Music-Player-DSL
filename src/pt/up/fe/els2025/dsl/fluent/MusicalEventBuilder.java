package pt.up.fe.els2025.dsl.fluent;

public interface MusicalEventBuilder<T extends MusicalEventBuilder<T>> {
    /** Set duration in beats (quarters). */
    T beats(double beats);

    /** Optional: set explicit start (beats from start of measure).*/
    T at(double startBeat);

    /** Finalize the event and return to the measure chain. */
    MeasureBuilder add();
}