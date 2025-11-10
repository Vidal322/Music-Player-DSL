package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;
import pt.up.fe.els2025.utils.Utils;

import javax.sound.midi.Track;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class TrackBuilder {

    final SequenceBuilder parent;
    final TrackDto out = new TrackDto();

    final double ticksPerBeat;
    final double beatsPerMeasure;

    double cursorBeat = 0.0;     // absolute position in beats from track start
    double barStartBeat = 0.0;   // absolute start beat of current bar
    int defaultVelocity = 100;

    PitchContext pitchCtx;

    int baseOctave;
    Set<String> keySharps;
    Set<String> keyFlats;
    String keyName;
    String instrumentName = "Piano";

    // Real multi-measure support
    final List<MeasureDto> measures = new ArrayList<>();
    MeasureDto currentMeasure;

    TrackBuilder(SequenceBuilder parent, int channel, int baseOctave,
                 Set<String> keySharps, Set<String> keyFlats, String keyName) {

        this.parent = parent;
        this.out.channel = channel;
        this.out.program = 0; // set via instrument()
        this.ticksPerBeat = parent.ticksPerBeat();
        this.beatsPerMeasure = parent.beatsPerMeasure();

        this.keyName = keyName;

        this.pitchCtx = new PitchContext(baseOctave, keySharps, keyFlats);

        // start with an empty first measure
        startNewMeasure();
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

    /**
     * Explicitly begin a new measure.
     * If we are mid-bar, snap the cursor to the next bar boundary first.
     */
    public TrackBuilder measure() {
        double inBar = cursorBeat - barStartBeat;

        if (inBar > 0) {
            double toNext = Math.ceil(inBar / beatsPerMeasure) * beatsPerMeasure - inBar;
            cursorBeat += toNext;
            barStartBeat = cursorBeat;
            startNewMeasure();
            return this;
        }

        // inBar == 0: we are exactly on a bar line
        // only start a new measure if the current one already has events
        if (currentMeasure != null && currentMeasure.events != null && !currentMeasure.events.isEmpty()) {
            barStartBeat = cursorBeat;
            startNewMeasure();
        }
        return this;
    }

    /** Advance time without creating events. */
    public TrackBuilder advance(double beats) {
        cursorBeat += beats;
        // ensure bar windows keep up if we moved beyond current bar
        while (cursorBeat > barStartBeat + beatsPerMeasure) {
            barStartBeat += beatsPerMeasure;
            startNewMeasure();
        }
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
    public RestBuilder rest(double beats) {
        return new RestBuilder(this).beats(beats);
    }

    /* ================= Finalization ================= */

    public SequenceBuilder endTrack() {
        // Sort events inside each measure
        for (MeasureDto m : measures) {
            if (m.events == null) continue;
            m.events.sort(Comparator
                    .comparingDouble(EventDto::getStart)
                    .thenComparingInt(e -> (e instanceof NoteEventDto n) ? n.pitch : 0));
        }

        out.measures = measures;
        return parent.addTrack(out);
    }

    /* ================= Helpers for Builders ================= */

    void addNoteEvent(NoteEventDto n) {
        addEventIntoCorrectMeasure(n);
    }

    void addRestEvent(RestEventDto r) {
        addEventIntoCorrectMeasure(r);
    }

    void advanceCursor(double beats) {
        cursorBeat += beats;
        while (cursorBeat > barStartBeat + beatsPerMeasure) {
            barStartBeat += beatsPerMeasure;
            startNewMeasure();
        }
    }

    double currentBeat() {
        return cursorBeat;
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /* ================= Internal measure management ================= */

    private void startNewMeasure() {
        MeasureDto m = new MeasureDto();
        m.events = new ArrayList<>();
        measures.add(m);
        currentMeasure = m;
    }

    /**
     * Place an event in the appropriate measure based on its absolute start time.
     * If the event starts beyond current bar, create intermediate empty measures as needed.
     */
    private void addEventIntoCorrectMeasure(EventDto e) {
        // Move forward to the measure that contains e.start (absolute)
        while (e.getStart() >= barStartBeat + beatsPerMeasure) {
            barStartBeat += beatsPerMeasure;
            startNewMeasure();
        }

        // Convert absolute start -> measure-local start
        double local = e.getStart() - barStartBeat;

        if (e instanceof NoteEventDto n) {
            n.start = local;
        } else if (e instanceof RestEventDto r) {
            r.start = local;
        }

        currentMeasure.events.add(e);
    }

    /* ================= Aliases ================= */

    /**
     * Play a single note.
     */
    public NoteBuilder play(String pitchSymbol) {
        return note(pitchSymbol);
    }

    public NoteBuilder play(int pitch) {
        return note(pitch);
    }

    /**
     * Play a chord.
     */
    public ChordBuilder play(String... pitchSymbols) {
        return chord(pitchSymbols);
    }

    public ChordBuilder play(int... pitches) {
        return chord(pitches);
    }
}
