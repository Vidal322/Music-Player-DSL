package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.engine.FlattenedTrack;
import pt.up.fe.els2025.semanticModel.dto.TimeSignatureDto;
import pt.up.fe.els2025.semanticModel.dto.KeySignatureMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SequenceBuilder {
    int ppq = 16;
    int bpm = 120;
    int tsNum = 4, tsDen = 4;

    // NEW: sequence-level pitch context defaults
    String defaultKey = "C";
    int defaultBaseOctave = 4;

    final List<FlattenedTrack> tracks = new ArrayList<>();

    public SequenceBuilder ppq(int ticksPerQuarter) { this.ppq = ticksPerQuarter; return this; }
    public SequenceBuilder bpm(int bpm) { this.bpm = bpm; return this; }
    public SequenceBuilder timeSig(int numerator, int denominator) { this.tsNum = numerator; this.tsDen = denominator; return this; }

    // NEW: sequence-level key / base octave
    public SequenceBuilder key(String key) {
        // validate
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.defaultKey = key;
        return this;
    }
    public SequenceBuilder baseOctave(int octave) {
        if (octave < 0 || octave > 9) throw new IllegalArgumentException("baseOctave must be 0..9");
        this.defaultBaseOctave = octave;
        return this;
    }

    public TrackBuilder track(int channel) {
        // resolve sequence-level context for this new track
        Set<String> sharps = KeySignatureMap.KEY_SHARPS.get(defaultKey);
        Set<String> flats  = KeySignatureMap.KEY_FLATS.get(defaultKey);
        return new TrackBuilder(this, channel, defaultBaseOctave, sharps, flats, defaultKey);
    }

    SequenceBuilder addTrack(FlattenedTrack t) { tracks.add(t); return this; }

    public FlattenedSequence build() {
        var fs = new FlattenedSequence();
        fs.ticksPerQuarterNote = ppq;
        fs.bpm = bpm;
        fs.tracks = tracks;
        return fs;
    }

    /* timing helpers for TrackBuilder */
    double ticksPerBeat() { return ppq * (4.0 / tsDen); }
    double beatsPerMeasure() { return tsNum * (4.0 / tsDen); }
}
