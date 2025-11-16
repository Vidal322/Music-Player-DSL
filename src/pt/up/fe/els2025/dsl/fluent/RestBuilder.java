package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.RestEventDto;

public final class RestBuilder implements MusicalEventBuilder<RestBuilder> {
    private final MeasureBuilder mb;
    private double beats = 1.0;
    private Double startLocal = null;

    RestBuilder(MeasureBuilder mb) { this.mb = mb; }

    @Override public RestBuilder beats(double beats) { this.beats = beats; return this; }
    public RestBuilder dot() { this.beats *= 1.5; return this; } // dotted rest

    @Override public RestBuilder at(double startBeatInMeasure) { this.startLocal = startBeatInMeasure; return this; }

    @Override
    public MeasureBuilder add() {
        double start = (startLocal != null) ? startLocal : mb.localCursor();
        RestEventDto r = new RestEventDto(
                start,
                beats
        );

        mb.addEvent(r);
        if (startLocal == null) mb.advance(beats);
        return mb;
    }

    // =========== Aliases ============
    public RestBuilder for_(double beats) { return beats(beats); }

}
