package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class NoteBuilder extends AbstractEventBuilder<NoteBuilder> {


    private Integer pitch;
    private Integer velocity;
    private boolean tieToNext;
    private boolean staccato = false;
    private final double staccato_duration = .1;

    NoteBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        super(m, pitchCtx);
        this.velocity = m.velocity;
    }

    public NoteBuilder pitch(int midi) {
        this.pitch = midi;
        return this;
    }

    public NoteBuilder pitch(String symbol) {
        assert pitchCtx != null;
        this.pitch = Utils.noteToMidiPitch(symbol, pitchCtx);
        return this;
    }

    public NoteBuilder velocity(int vel) {
        this.velocity = Utils.clamp(vel, 1, 127);
        return this;
    }

    public NoteBuilder dot() {
        this.beats *= 1.5;
        return this;
    }      // dotted

    public NoteBuilder staccato() {
        this.staccato = true;
        return this;
    } // staccato

    public NoteBuilder tie() {
        this.tieToNext = true;
        return this;
    }

    @Override
    public NoteBuilder at(double startBeatInMeasure) {
        this.startLocal = startBeatInMeasure;
        return this;
    }

    @Override
    public NoteEventDto build() {
        double start = (startLocal != null) ? startLocal : measure.localCursor();
        return new NoteEventDto(
                pitch,
                null,
                velocity,
                start,
                staccato ? staccato_duration : beats,
                tieToNext
        );
    }

    @Override
    public MeasureBuilder add() {
        NoteEventDto n = build();
        measure.addEvent(n);

        if (startLocal == null) {
            measure.advance(beats); // advance only if not explicitly positioned
        }
        return measure;
    }



}
