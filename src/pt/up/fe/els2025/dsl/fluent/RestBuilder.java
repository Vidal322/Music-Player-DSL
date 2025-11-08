package pt.up.fe.els2025.dsl.fluent;

public final class RestBuilder implements MusicalEventBuilder<RestBuilder> {
    private final TrackBuilder t;
    private double beats = 1.0;
    private Double startBeatOverride = null;

    RestBuilder(TrackBuilder t) { this.t = t; }

    @Override public RestBuilder beats(double beats) { this.beats = beats; return this; }
    @Override public RestBuilder at(double startBeat) { this.startBeatOverride = startBeat; return this; }

    @Override
    public TrackBuilder add() {
        // no MIDI events; only time advancement if not positioned explicitly in the past
        if (startBeatOverride == null) {
            t.cursorBeat += beats;
        } else {
            // explicit placement: if user schedules a rest at a fixed location that is >= cursor,
            // move the cursor to end of that rest; else leave cursor unchanged (rest is "out-of-time").
            double end = startBeatOverride + beats;
            if (end > t.cursorBeat) t.cursorBeat = end;
        }
        return t;
    }
}
