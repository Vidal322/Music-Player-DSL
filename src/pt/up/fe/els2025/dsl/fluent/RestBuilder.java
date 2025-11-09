package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.RestEventDto;

public final class RestBuilder implements MusicalEventBuilder<RestBuilder> {
    private final TrackBuilder t;
    private double beats = 1.0;
    private Double startBeatOverride = null;

    RestBuilder(TrackBuilder t) {
        this.t = t;
    }

    @Override
    public RestBuilder beats(double beats) {
        this.beats = beats;
        return this;
    }

    @Override
    public RestBuilder at(double startBeat) {
        this.startBeatOverride = t.barStartBeat + startBeat;
        return this;
    }

    @Override
    public TrackBuilder add() {
        double start = (startBeatOverride != null) ? startBeatOverride : t.currentBeat();

        RestEventDto rest = new RestEventDto();
        rest.start = start;
        rest.length = this.beats;

        t.addRestEvent(rest);

        // Advance the cursor automatically unless placed explicitly in the past/future
        if (startBeatOverride == null) {
            t.advanceCursor(this.beats);
        } else {
            double end = startBeatOverride + beats;
            if (end > t.currentBeat()) {
                t.advanceCursor(end - t.currentBeat());
            }
        }

        return t;
    }
}
