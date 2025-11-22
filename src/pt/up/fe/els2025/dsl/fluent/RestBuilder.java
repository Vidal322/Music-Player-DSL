package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.semanticModel.dto.RestEventDto;

public final class RestBuilder extends AbstractEventBuilder<RestBuilder> {

    public RestBuilder(MeasureBuilder measure) {
        super(measure);
    }

    public RestBuilder dot() { this.beats *= 1.5; return this; } // dotted rest

    @Override public RestBuilder at(double startBeatInMeasure) { this.startLocal = startBeatInMeasure; return this; }

    @Override public RestEventDto build() {
        double start = (startLocal != null) ? startLocal : measure.localCursor();
        return new RestEventDto(
                start,
                beats
        );
    }

    @Override
    public MeasureBuilder add() {
        RestEventDto r = build();
        measure.addEvent(r);
        if (startLocal == null) measure.advance(beats);
        return measure;
    }


}
