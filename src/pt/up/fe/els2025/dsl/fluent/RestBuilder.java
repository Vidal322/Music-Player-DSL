package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.RestEventDto;

public final class RestBuilder implements MusicalEventBuilder<RestBuilder> {
    private final MeasureBuilder m;
    private double beats = 1.0;
    private Double startLocal = null;

    RestBuilder(MeasureBuilder m) { this.m = m; }

    @Override public RestBuilder beats(double beats) { this.beats = beats; return this; }

    public RestBuilder dot() { this.beats *= 1.5; return this; } // dotted rest

    @Override public RestBuilder at(double startBeatInMeasure) { this.startLocal = startBeatInMeasure; return this; }

    @Override public RestEventDto build() {
        double start = (startLocal != null) ? startLocal : m.localCursor();
        return new RestEventDto(
                start,
                beats
        );
    }

    @Override
    public MeasureBuilder add() {
        RestEventDto r = build();
        m.addEvent(r);
        if (startLocal == null) m.advance(beats);
        return m;
    }

    // =========== Aliases ============
    public RestBuilder for_(double beats) { return beats(beats); }

}
