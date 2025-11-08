package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.engine.FlattenedNote;

public final class ChordBuilder implements MusicalEventBuilder<ChordBuilder> {
    private final TrackBuilder t;
    private int[] pitches = new int[0];
    private int velocity = 100;
    private double beats = 1.0;
    private Double startBeatOverride = null;

    ChordBuilder(TrackBuilder t) { this.t = t; }

    public ChordBuilder pitches(int... midiPitches) { this.pitches = midiPitches; return this; }
    public ChordBuilder pitches(String... symbols) {
        int[] midi = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            midi[i] = pt.up.fe.els2025.utils.Utils.noteToMidiPitch(symbols[i],
                    t.baseOctave, t.keySharps, t.keyFlats);
        }
        return pitches(midi);
    }

    public ChordBuilder velocity(int vel) { this.velocity = TrackBuilder.clamp(vel,1,127); return this; }
    @Override public ChordBuilder beats(double beats) { this.beats = beats; return this; }
    @Override public ChordBuilder at(double startBeat) { this.startBeatOverride = startBeat; return this; }

    @Override
    public TrackBuilder add() {
        double start = startBeatOverride != null ? startBeatOverride : t.cursorBeat;
        long on  = t.toTick(start);
        long off = t.toTick(start + beats);
        for (int p : pitches) {
            t.out.notes.add(new FlattenedNote(t.out.channel, p, velocity, on, off));
        }
        if (startBeatOverride == null) t.cursorBeat += beats;
        return t;
    }
}
