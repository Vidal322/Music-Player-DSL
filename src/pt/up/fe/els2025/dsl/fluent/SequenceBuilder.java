package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;
import pt.up.fe.els2025.utils.Utils;

import javax.sound.midi.Sequence;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SequenceBuilder {

    private int ppq = 16;
    private int bpm = 120;
    private int tsNum = 4, tsDen = 4;

    // sequence-level pitch context defaults
    private final String defaultKey = "C";
    private final int defaultBaseOctave = 4;
    private final PitchContext pitchCtx;

    private int velocity = 100;

    private final List<TrackDto> tracks = new ArrayList<>();

    public SequenceBuilder() {
        Set<String> keyFlats = KeySignatureMap.KEY_FLATS.get(defaultKey);
        Set<String> keySharps = KeySignatureMap.KEY_SHARPS.get(defaultKey);
        this.pitchCtx = new PitchContext(defaultBaseOctave, keySharps, keyFlats);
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

    public SequenceBuilder velocity(int vel) {
        this.velocity = Utils.clamp(vel, 1, 127);
        return this;
    }

    public SequenceBuilder key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.pitchCtx.setKey(
                KeySignatureMap.KEY_SHARPS.get(key),
                KeySignatureMap.KEY_FLATS.get(key)
        );
        return this;
    }

    public SequenceBuilder baseOctave(int octave) {
        this.pitchCtx.setOctave(octave);
        return this;
    }

    /* ========================== Track Builders ========================== */

    public TrackBuilder track(String instrumentName) {
        var info = InstrumentMap.INSTRUMENTS.get(instrumentName);
        if (info == null)
            throw new IllegalArgumentException("Unknown instrument: " + instrumentName +
                    ". Valid instruments: " + InstrumentMap.INSTRUMENTS.keySet());

        return new TrackBuilder(this,pitchCtx, velocity).instrument(instrumentName);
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
