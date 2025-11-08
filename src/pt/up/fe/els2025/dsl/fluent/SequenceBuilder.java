package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.engine.FlattenedTrack;
import pt.up.fe.els2025.semanticModel.dto.TimeSignatureDto;

import java.util.ArrayList;
import java.util.List;

public final class SequenceBuilder {
    int ppq = 16;
    int bpm = 120;
    int tsNum = 4, tsDen = 4;

    final List<FlattenedTrack> tracks = new ArrayList<>();

    public SequenceBuilder ppq(int ticksPerQuarter) { this.ppq = ticksPerQuarter; return this; }
    public SequenceBuilder bpm(int bpm) { this.bpm = bpm; return this; }
    public SequenceBuilder timeSig(int numerator, int denominator) { this.tsNum = numerator; this.tsDen = denominator; return this; }

    public TrackBuilder track(int channel) {
        return new TrackBuilder(this, channel);
    }

    SequenceBuilder addTrack(FlattenedTrack t) { tracks.add(t); return this; }

    public FlattenedSequence build() {
        var fs = new FlattenedSequence();
        fs.ticksPerQuarterNote = ppq;
        fs.bpm = bpm;
        fs.tracks = tracks;
        return fs;
    }

    /* package-private timing helpers for TrackBuilder */
    double ticksPerBeat() { return ppq * (4.0 / tsDen); }
    double beatsPerMeasure() { return tsNum * (4.0 / tsDen); }
}
