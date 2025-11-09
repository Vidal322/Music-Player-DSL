package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;

import java.util.ArrayList;
import java.util.List;

public final class SequenceBuilder {

    private int ppq = 16;
    private int bpm = 120;
    private int tsNum = 4, tsDen = 4;

    // sequence-level pitch context defaults
    private String defaultKey = "C";
    private int defaultBaseOctave = 4;

    private final List<TrackDto> tracks = new ArrayList<>();

    /* ========================== Basic Configuration ========================== */

    public SequenceBuilder ppq(int ticksPerQuarter) {
        this.ppq = ticksPerQuarter;
        return this;
    }

    public SequenceBuilder bpm(int bpm) {
        this.bpm = bpm;
        return this;
    }

    public SequenceBuilder timeSig(int numerator, int denominator) {
        this.tsNum = numerator;
        this.tsDen = denominator;
        return this;
    }

    public SequenceBuilder key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.defaultKey = key;
        return this;
    }

    public SequenceBuilder baseOctave(int octave) {
        if (octave < 0 || octave > 9)
            throw new IllegalArgumentException("baseOctave must be 0..9");
        this.defaultBaseOctave = octave;
        return this;
    }

    /* ========================== Track Builders ========================== */

    public TrackBuilder track(String instrumentName) {
        var info = InstrumentMap.INSTRUMENTS.get(instrumentName);
        if (info == null)
            throw new IllegalArgumentException("Unknown instrument: " + instrumentName +
                    ". Valid instruments: " + InstrumentMap.INSTRUMENTS.keySet());

        return new TrackBuilder(
                this,
                info.channel,
                defaultBaseOctave,
                KeySignatureMap.KEY_SHARPS.get(defaultKey),
                KeySignatureMap.KEY_FLATS.get(defaultKey),
                defaultKey
        ).instrument(instrumentName);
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
