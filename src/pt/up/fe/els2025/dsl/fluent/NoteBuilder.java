package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;

import static pt.up.fe.els2025.utils.Utils.noteToMidiPitch;

public final class NoteBuilder implements MusicalEventBuilder<NoteBuilder> {
    private final TrackBuilder t;

    private int pitch;
    private int velocity = 100;
    private double beats = 1.0;
    private Double startBeatOverride = null; // if set, cursor won't auto-advance
    private boolean tieToNext = false;

    NoteBuilder(TrackBuilder t) {
        this.t = t;
    }

    /** Set pitch as MIDI number (0–127). */
    public NoteBuilder pitch(int midiPitch) {
        this.pitch = midiPitch;
        return this;
    }

    /** Set pitch from symbolic note (e.g., "C4", "F#5", "=E3", "Bb+1"). */
    public NoteBuilder pitch(String symbol) {
        int midi = noteToMidiPitch(symbol, t.pitchCtx.baseOctave(), t.pitchCtx.keySharps(), t.pitchCtx.keyFlats());
        return pitch(midi);
    }

    /** Set note-on velocity (1–127). */
    public NoteBuilder velocity(int vel) {
        this.velocity = TrackBuilder.clamp(vel, 1, 127);
        return this;
    }
    /** Don't Off note at the end of the measure*/
    public NoteBuilder tie() {
        this.tieToNext = true;
        return this;
    }
    /** Dotted note beats increases by 50% */
    public NoteBuilder dot() {
        this.beats *= 1.5;
        return this;
    }

    /** Duration in beats. */
    @Override
    public NoteBuilder beats(double beats) {
        this.beats = beats;
        return this;
    }

    /** Absolute start position in beats  */
    @Override
    public NoteBuilder at(double startBeat) {
        this.startBeatOverride = t.barStartBeat + startBeat;
        return this;
    }

    /** Emit NoteEventDto into the parent TrackDto. */
    @Override
    public TrackBuilder add() {
        double start = (startBeatOverride != null) ? startBeatOverride : t.currentBeat();

        NoteEventDto n = new NoteEventDto();
        n.pitch = this.pitch;
        n.velocity = this.velocity;
        n.start = start;
        n.length = this.beats;
        n.tieToNext = tieToNext;

        t.addNoteEvent(n);

        if (startBeatOverride == null) {
            t.advanceCursor(this.beats);
        }
        return t;
    }

    /** Alias for beats()  */

    public NoteBuilder for_(double beats) {
        return beats(beats);
    }
    
}
