package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.engine.FlattenedNote;
import pt.up.fe.els2025.engine.FlattenedTrack;
import pt.up.fe.els2025.semanticModel.dto.KeySignatureMap;
import pt.up.fe.els2025.utils.Utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Set;

public final class TrackBuilder {
    final SequenceBuilder parent;
    final FlattenedTrack out = new FlattenedTrack();

    final double ticksPerBeat;
    final double beatsPerMeasure;

    double cursorBeat = 0.0;
    double barStartBeat = 0.0;
    int defaultVelocity = 100;

    // NEW: track-level pitch context (can override sequence defaults)
    int baseOctave;
    Set<String> keySharps;
    Set<String> keyFlats;
    String keyName;

    TrackBuilder(SequenceBuilder parent, int channel, int baseOctave, Set<String> keySharps, Set<String> keyFlats, String keyName) {
        this.parent = parent;
        this.out.channel = channel;
        this.out.notes = new ArrayList<>();
        this.ticksPerBeat = parent.ticksPerBeat();
        this.beatsPerMeasure = parent.beatsPerMeasure();

        this.baseOctave = baseOctave;
        this.keySharps = keySharps;
        this.keyFlats = keyFlats;
        this.keyName = keyName;
    }

    /* ================= Configuration ================= */

    public TrackBuilder program(int program) { this.out.program = program; return this; }

    public TrackBuilder defaultVelocity(int vel) { this.defaultVelocity = clamp(vel,1,127); return this; }

    // NEW: per-track key/base octave overrides
    public TrackBuilder key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.keyName = key;
        this.keySharps = KeySignatureMap.KEY_SHARPS.get(key);
        this.keyFlats  = KeySignatureMap.KEY_FLATS.get(key);
        return this;
    }
    public TrackBuilder baseOctave(int octave) {
        if (octave < 0 || octave > 9) throw new IllegalArgumentException("baseOctave must be 0..9");
        this.baseOctave = octave;
        return this;
    }

    /* ================= Temporal navigation ================= */

    public TrackBuilder measure() {
        double inBar = cursorBeat - barStartBeat;
        if (inBar > 0) {
            double toNext = Math.ceil(inBar / beatsPerMeasure) * beatsPerMeasure - inBar;
            cursorBeat += toNext;
        }
        barStartBeat = cursorBeat;
        return this;
    }

    public TrackBuilder advance(double beats) { cursorBeat += beats; return this; }

    /* ================= Musical elements ================= */

    // Numeric pitch version (kept as-is)
    public NoteBuilder note(int pitch) {
        return new NoteBuilder(this).pitch(pitch).velocity(defaultVelocity);
    }

    // NEW: symbolic pitch version using Utils.noteToMidiPitch(...)
    public NoteBuilder note(String pitchSymbol) {
        int midi = Utils.noteToMidiPitch(pitchSymbol, baseOctave, keySharps, keyFlats);
        return new NoteBuilder(this).pitch(midi).velocity(defaultVelocity);
    }

    // Numeric chord
    public ChordBuilder chord(int... pitches) {
        return new ChordBuilder(this).pitches(pitches).velocity(defaultVelocity);
    }

    // NEW: symbolic chord
    public ChordBuilder chord(String... pitchSymbols) {
        int[] midi = new int[pitchSymbols.length];
        for (int i = 0; i < pitchSymbols.length; i++) {
            midi[i] = Utils.noteToMidiPitch(pitchSymbols[i], baseOctave, keySharps, keyFlats);
        }
        return new ChordBuilder(this).pitches(midi).velocity(defaultVelocity);
    }

    public RestBuilder rest() { return new RestBuilder(this); }

    /* ================= Finalization ================= */

    public SequenceBuilder endTrack() {
        out.notes.sort(Comparator
                .comparingLong((FlattenedNote n) -> n.onTick)
                .thenComparingInt(n -> n.pitch));
        return parent.addTrack(out);
    }

    /* ================= Internal helpers ================= */

    long toTick(double beats) { return Math.round(beats * ticksPerBeat); }
    static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    void addFlattenedNote(FlattenedNote note) { out.notes.add(note); }
    void advanceCursor(double beats) { cursorBeat += beats; }
}
