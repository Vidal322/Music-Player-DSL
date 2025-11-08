package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.engine.FlattenedNote;

import static pt.up.fe.els2025.utils.Utils.noteToMidiPitch;

public final class NoteBuilder implements MusicalEventBuilder<NoteBuilder> {
    private final TrackBuilder t;
    private int pitch;
    private int velocity = 100;
    private double beats = 1.0;
    private Double startBeatOverride = null; // if set, do not advance cursor automatically

    NoteBuilder(TrackBuilder t) { this.t = t; }

    public NoteBuilder pitch(int midiPitch) { this.pitch = midiPitch; return this; }

    public NoteBuilder pitch(String symbol) {
        int midi = noteToMidiPitch(symbol,
                t.baseOctave, t.keySharps, t.keyFlats);
        return pitch(midi);
    }

    public NoteBuilder velocity(int vel) { this.velocity = TrackBuilder.clamp(vel,1,127); return this; }
    @Override public NoteBuilder beats(double beats) { this.beats = beats; return this; }
    @Override public NoteBuilder at(double startBeat) { this.startBeatOverride = startBeat; return this; }

    @Override
    public TrackBuilder add() {
        double start = startBeatOverride != null ? startBeatOverride : t.cursorBeat;
        long on  = t.toTick(start);
        long off = t.toTick(start + beats);
        t.out.notes.add(new FlattenedNote(t.out.channel, pitch, velocity, on, off));
        if (startBeatOverride == null) t.cursorBeat += beats;
        return t;
    }
}
