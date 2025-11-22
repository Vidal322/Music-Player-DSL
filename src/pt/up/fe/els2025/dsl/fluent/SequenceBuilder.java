package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;
import pt.up.fe.els2025.semanticModel.dto.TimeSignatureDto;
import pt.up.fe.els2025.semanticModel.dto.TrackDto;

public final class SequenceBuilder extends AbstractGroupBuilder<SequenceBuilder>
        implements Builder<SequenceDto> {

    private int ppq = 16;
    private int bpm = 120;
    private int tsNum = 4, tsDen = 4;

    private String defaultInstrumentName = "Piano";

    private final List<TrackDto> tracks = new ArrayList<>();

    public SequenceBuilder(PitchContext pitchCtx, int velocity) {
        super(pitchCtx, velocity);
    }

    /* ========================== Basic Configuration ========================== */

    public SequenceBuilder bpm(int bpm) {
        this.bpm = bpm;
        return this;
    }

    public SequenceBuilder timeSig(int numerator, int denominator) {
        this.tsNum = numerator;
        this.tsDen = denominator;
        return this;
    }


    /* ========================== Track Builders ========================== */
    public TrackBuilder track(String instrumentName) {

        return new TrackBuilder(this, pitchCtx, velocity).instrument(instrumentName);
    }

    public TrackBuilder track() {

        return new TrackBuilder(this, pitchCtx, velocity).instrument(this.defaultInstrumentName);
    }

    SequenceBuilder addTrack(TrackDto t) {
        tracks.add(t);
        return this;
    }

    /* ========================== Build DTO ========================== */
    public SequenceDto build() {
        SequenceDto dto = new SequenceDto();
        dto.bpm = bpm;
        dto.timeSignatureDto = new TimeSignatureDto(tsNum, tsDen);
        dto.tracks = tracks;
        return dto;
    }

    /* ========================== Timing helpers for TrackBuilder ========================== */
    double ticksPerBeat() {
        return ppq * (4.0 / tsDen);
    }

    double beatsPerMeasure() {
        return tsNum * (4.0 / tsDen);
    }
}
