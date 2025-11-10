package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;

import static pt.up.fe.els2025.utils.Utils.noteToMidiPitch;

public final class ChordBuilder implements MusicalEventBuilder<ChordBuilder> {
    private final TrackBuilder t;
    private int[] pitches = new int[0];
    private int velocity = 100;
    private double beats = 1.0;
    private Double startBeatOverride = null;
    private boolean tieToNext = false;

    ChordBuilder(TrackBuilder t) { this.t = t; }

    /** Set pitches as MIDI numbers (0–127). */
    public ChordBuilder pitches(int... midiPitches) {
        this.pitches = midiPitches;
        return this;
    }

    /** Set pitches from symbolic notes (e.g., "C4","E4","G4"). */
    public ChordBuilder pitches(String... symbols) {
        int[] midi = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            midi[i] = noteToMidiPitch(symbols[i], t.pitchCtx.baseOctave(), t.pitchCtx.keySharps(), t.pitchCtx.keyFlats());
        }
        return pitches(midi);
    }

    /** Apply the same velocity to all chord tones. */
    public ChordBuilder velocity(int vel) {
        this.velocity = TrackBuilder.clamp(vel, 1, 127);
        return this;
    }
    /** Don't off note at the end of the measure */
    public ChordBuilder tieToNext() {
        this.tieToNext = true;
        return this;
    }
    /** Dotted chords' beats increase by 50% */
    public ChordBuilder dot() {
        this.beats *= 1.5;
        return this;
    }
    /** Duration in beats. */
    @Override
    public ChordBuilder beats(double beats) {
        this.beats = beats;
        return this;
    }

    /** Absolute start position in beats (optional). */
    @Override
    public ChordBuilder at(double startBeat) {
        this.startBeatOverride = t.barStartBeat + startBeat;
        return this;
    }

    /** Emit NoteEventDtos (one per pitch) with identical start/length/velocity. */
    @Override
    public TrackBuilder add() {
        double start = (startBeatOverride != null) ? startBeatOverride : t.currentBeat();

        for (int p : pitches) {
            NoteEventDto n = new NoteEventDto();
            n.pitch = p;
            n.velocity = this.velocity;
            n.start = start;
            n.length = this.beats;
            n.tieToNext= tieToNext;
            t.addNoteEvent(n);
        }

        if (startBeatOverride == null) {
            t.advanceCursor(this.beats);
        }
        return t;
    }

    public ChordBuilder for_(double beats) { return beats(beats); }

}
