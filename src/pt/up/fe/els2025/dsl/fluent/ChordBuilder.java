package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class ChordBuilder extends AbstractEventBuilder<ChordBuilder> {

    private int[] pitches = new int[0];
    private int velocity;
    private boolean tieToNext = false;

    ChordBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        super(m, pitchCtx);
        this.velocity = m.velocity;
    }

    public ChordBuilder pitches(int... midi) {
        this.pitches = midi;
        return this;
    }

    public ChordBuilder pitches(String... symbols) {
        int[] pitches = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            assert this.pitchCtx != null;
            int midi = Utils.noteToMidiPitch(symbols[i], this.pitchCtx);
            pitches[i] = midi;
        }
        this.pitches = pitches;
        return this;
    }

    public ChordBuilder velocity(int vel) {
        this.velocity = Utils.clamp(vel, 1, 127);
        return this;
    }

    public ChordBuilder dot() {
        this.beats *= 1.5;
        return this;
    }

    public ChordBuilder tie() {
        this.tieToNext = true;
        return this;
    }

    @Override
    public ChordBuilder at(double startBeatInMeasure) {
        this.startLocal = startBeatInMeasure;
        return this;
    }

    @Override
    public NoteEventDto build() {
        double start = (startLocal != null) ? startLocal : measure.localCursor();

        List<Integer> ps = new ArrayList<>(pitches.length);
        for (int p : pitches) {
            ps.add(p);
        }

        return new NoteEventDto(
                null,
                ps,
                velocity,
                start,
                beats,
                tieToNext
        );
    }

    @Override
    public MeasureBuilder add() {
        NoteEventDto n = build();
        measure.addEvent(n);

        if (startLocal == null) {
            measure.advance(beats);
        }
        return measure;
    }


}
