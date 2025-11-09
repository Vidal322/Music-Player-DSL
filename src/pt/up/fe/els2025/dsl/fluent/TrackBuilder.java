package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;
import pt.up.fe.els2025.utils.Utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class TrackBuilder {

    final SequenceBuilder parent;
    final TrackDto out = new TrackDto();

    final double ticksPerBeat;
    final double beatsPerMeasure;

    double cursorBeat = 0.0;
    double barStartBeat = 0.0;
    int defaultVelocity = 100;

    int baseOctave;
    Set<String> keySharps;
    Set<String> keyFlats;
    String keyName;
    String instrumentName = "Piano";

    // Keep a running list of events (for now all in a single measure)
    final List<EventDto> currentEvents = new ArrayList<>();

    TrackBuilder(SequenceBuilder parent, int channel, int baseOctave,
                 Set<String> keySharps, Set<String> keyFlats, String keyName) {

        this.parent = parent;
        this.out.channel = channel;
        this.out.program = 0; // will be set via instrument()
        this.ticksPerBeat = parent.ticksPerBeat();
        this.beatsPerMeasure = parent.beatsPerMeasure();
        this.baseOctave = baseOctave;
        this.keySharps = keySharps;
        this.keyFlats = keyFlats;
        this.keyName = keyName;
    }

    /* ================= Configuration ================= */

    public TrackBuilder program(int program) {
        this.out.program = program;
        return this;
    }

    public TrackBuilder defaultVelocity(int vel) {
        this.defaultVelocity = clamp(vel, 1, 127);
        return this;
    }

    public TrackBuilder instrument(String name) {
        var info = InstrumentMap.INSTRUMENTS.get(name);
        if (info == null)
            throw new IllegalArgumentException("Unknown instrument: " + name +
                    ". Valid: " + InstrumentMap.INSTRUMENTS.keySet());
        this.instrumentName = name;
        this.out.channel = info.channel;
        this.out.program = info.program;
        return this;
    }

    public TrackBuilder key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.keyName = key;
        this.keySharps = KeySignatureMap.KEY_SHARPS.get(key);
        this.keyFlats = KeySignatureMap.KEY_FLATS.get(key);
        return this;
    }

    public TrackBuilder baseOctave(int octave) {
        if (octave < 0 || octave > 9)
            throw new IllegalArgumentException("baseOctave must be 0..9");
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

    public TrackBuilder advance(double beats) {
        cursorBeat += beats;
        return this;
    }

    /* ================= Musical elements ================= */

    // Numeric note
    public NoteBuilder note(int pitch) {
        return new NoteBuilder(this).pitch(pitch).velocity(defaultVelocity);
    }

    // Symbolic note using Utils
    public NoteBuilder note(String pitchSymbol) {
        int midi = Utils.noteToMidiPitch(pitchSymbol, baseOctave, keySharps, keyFlats);
        return new NoteBuilder(this).pitch(midi).velocity(defaultVelocity);
    }

    // Numeric chord
    public ChordBuilder chord(int... pitches) {
        return new ChordBuilder(this).pitches(pitches).velocity(defaultVelocity);
    }

    // Symbolic chord
    public ChordBuilder chord(String... pitchSymbols) {
        int[] midi = new int[pitchSymbols.length];
        for (int i = 0; i < pitchSymbols.length; i++) {
            midi[i] = Utils.noteToMidiPitch(pitchSymbols[i], baseOctave, keySharps, keyFlats);
        }
        return new ChordBuilder(this).pitches(midi).velocity(defaultVelocity);
    }

    // Rests
    public RestBuilder rest() {
        return new RestBuilder(this);
    }

    /* ================= Finalization ================= */

    public SequenceBuilder endTrack() {
        // Sort events by start time, then pitch
        currentEvents.sort(Comparator
                .comparingDouble(EventDto::getStart)
                .thenComparingInt(e -> (e instanceof NoteEventDto n) ? n.pitch : 0));

        // Wrap events into a single measure (for now)
        MeasureDto measure = new MeasureDto();
        measure.events = currentEvents;
        out.measures = List.of(measure);

        return parent.addTrack(out);
    }

    /* ================= Helpers for Builders ================= */

    void addNoteEvent(NoteEventDto n) {
        currentEvents.add(n);
    }

    void addRestEvent(RestEventDto r) {
        currentEvents.add(r);
    }

    void advanceCursor(double beats) {
        cursorBeat += beats;
    }

    double currentBeat() {
        return cursorBeat;
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
