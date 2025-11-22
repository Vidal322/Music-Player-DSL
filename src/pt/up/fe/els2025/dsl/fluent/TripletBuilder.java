package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class TripletBuilder extends AbstractEventBuilder<TripletBuilder> {

    private int[] pitches = new int[0];
    private int velocity;
    private boolean tieToNext = false;

    TripletBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        super(m, pitchCtx);
        this.velocity = m.velocity;
    }

    public TripletBuilder pitches(int... midi) {
        this.pitches = midi;
        return this;
    }

    public TripletBuilder pitches(String... symbols) {
        assert this.pitchCtx != null;

        int[] pitches = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            int midi = Utils.noteToMidiPitch(symbols[i], this.pitchCtx);
            pitches[i] = midi;
        }
        this.pitches = pitches;
        return this;
    }

    public TripletBuilder velocity(int vel) {
        this.velocity = Utils.clamp(vel, 1, 127);
        return this;
    }

    @Override
    public NoteEventDto build() {
        double tripletDuration = (beats * 2.0) / 3.0;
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
                tripletDuration,
                tieToNext
        );
    }

    @Override
    public MeasureBuilder add() {
        // Triplet: 3 notes in time of 2 beats.
        // Triplet duration = beats * 2.
        // Note duration = (beats * 2) / 3.

        double totalDuration = beats * 2.0;
        double noteDuration = totalDuration / 3.0;

        double currentStart = (startLocal != null) ? startLocal : measure.localCursor();

        for (int i = 0; i < 3; i++) {
            List<Integer> ps = new ArrayList<>();
            // If pitches are provided, use them. If fewer than 3, cycle
            if (pitches.length > 0) {
                ps.add(pitches[i % pitches.length]);
            }

            NoteEventDto n = new NoteEventDto(
                    null,
                    ps,
                    velocity,
                    currentStart,
                    noteDuration,
                    tieToNext
            );

            measure.addEvent(n);
            currentStart += noteDuration;
        }

        if (startLocal == null) {
            measure.advance(totalDuration);
        }
        return measure;
    }


}
