package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.engine.FlattenedNote;
import pt.up.fe.els2025.engine.FlattenedTrack;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Fluent builder for a single musical track within a sequence.
 *
 * Handles timing (cursor and measures), default parameters (velocity),
 * and delegates note/chord/rest creation to specialized builders.
 */
public final class TrackBuilder {
    final SequenceBuilder parent;
    final FlattenedTrack out = new FlattenedTrack();

    final double ticksPerBeat;
    final double beatsPerMeasure;

    double cursorBeat = 0.0;     // current position in beats
    double barStartBeat = 0.0;   // start beat of current measure
    int defaultVelocity = 100;

    TrackBuilder(SequenceBuilder parent, int channel) {
        this.parent = parent;
        this.out.channel = channel;
        this.out.notes = new ArrayList<>();
        this.ticksPerBeat = parent.ticksPerBeat();
        this.beatsPerMeasure = parent.beatsPerMeasure();
    }

    /* ================= Configuration ================= */

    /** Set the instrument program number for this track. */
    public TrackBuilder program(int program) {
        this.out.program = program;
        return this;
    }

    /** Set a default velocity used by all subsequently created notes/chords. */
    public TrackBuilder defaultVelocity(int vel) {
        this.defaultVelocity = clamp(vel, 1, 127);
        return this;
    }

    /* ================= Temporal navigation ================= */

    /** Begin a new measure — advance cursor to next measure boundary if needed. */
    public TrackBuilder measure() {
        double inBar = cursorBeat - barStartBeat;
        if (inBar > 0) {
            double toNext = Math.ceil(inBar / beatsPerMeasure) * beatsPerMeasure - inBar;
            cursorBeat += toNext;
        }
        barStartBeat = cursorBeat;
        return this;
    }

    /** Advance time by the given number of beats (rests). */
    public TrackBuilder advance(double beats) {
        cursorBeat += beats;
        return this;
    }

    /* ================= Musical elements ================= */

    /** Start building a single note. */
    public NoteBuilder note(int pitch) {
        return new NoteBuilder(this)
                .pitch(pitch)
                .velocity(defaultVelocity);
    }

    /** Start building a chord (multiple simultaneous pitches). */
    public ChordBuilder chord(int... pitches) {
        return new ChordBuilder(this)
                .pitches(pitches)
                .velocity(defaultVelocity);
    }

    /** Start building a rest (silence). */
    public RestBuilder rest() {
        return new RestBuilder(this);
    }

    /* ================= Finalization ================= */

    /** Finish this track and return to the parent SequenceBuilder. */
    public SequenceBuilder endTrack() {
        // Sort notes by start time (tick), then pitch
        out.notes.sort(Comparator
                .comparingLong((FlattenedNote n) -> n.onTick)
                .thenComparingInt(n -> n.pitch));
        return parent.addTrack(out);
    }

    /* ================= Internal helpers ================= */

    long toTick(double beats) {
        return Math.round(beats * ticksPerBeat);
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /* Called by NoteBuilder, ChordBuilder, RestBuilder when finalizing */
    void addFlattenedNote(FlattenedNote note) {
        out.notes.add(note);
    }

    /** Move cursor after a note/chord/rest of given length in beats. */
    void advanceCursor(double beats) {
        cursorBeat += beats;
    }
}
