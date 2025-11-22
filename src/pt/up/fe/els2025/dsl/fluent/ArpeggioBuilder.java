package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class ArpeggioBuilder extends AbstractEventBuilder<ArpeggioBuilder> {


    private int[] pitches = new int[0];
    private int velocity;
    private final boolean tieToNext = false;
    private double gap = 0.1;

    ArpeggioBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        super(m, pitchCtx);
        this.velocity = m.velocity;
    }

    public ArpeggioBuilder pitches(int... midi) {
        this.pitches = midi;
        return this;
    }

    public ArpeggioBuilder pitches(String... symbols) {
        int[] pitches = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            assert this.pitchCtx != null;
            int midi = Utils.noteToMidiPitch(symbols[i], this.pitchCtx);
            pitches[i] = midi;
        }
        this.pitches = pitches;
        return this;
    }

    public ArpeggioBuilder velocity(int vel) {
        this.velocity = Utils.clamp(vel, 1, 127);
        return this;
    }

    public ArpeggioBuilder gap(double gapInBeats) {
        this.gap = gapInBeats;
        return this;
    }

    @Override
    public NoteEventDto build() {
        double start = (startLocal != null) ? startLocal : measure.localCursor();

        List<Integer> ps = new ArrayList<>();
        if (pitches.length > 0) {
            ps.add(pitches[0]);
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
        double currentStart = (startLocal != null) ? startLocal : measure.localCursor();

        for (int i = 0; i < pitches.length; i++) {
            List<Integer> ps = new ArrayList<>();
            ps.add(pitches[i]);

            // Duration of this specific note:
            // It starts at currentStart + (i * gap)
            // It ends at currentStart + beats
            double noteStart = currentStart + (i * gap);
            double noteDuration = beats - (i * gap);

            // In case duration is not enough
            if (noteDuration <= 0) {
                noteDuration = gap;
            }

            NoteEventDto n = new NoteEventDto(
                    null,
                    ps,
                    velocity,
                    noteStart,
                    noteDuration,
                    tieToNext
            );

            measure.addEvent(n);
        }

        if (startLocal == null) {
            measure.advance(beats);
        }
        return measure;
    }


}
