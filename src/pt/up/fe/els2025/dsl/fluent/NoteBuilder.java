package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.utils.Utils;

public final class NoteBuilder implements MusicalEventBuilder<NoteBuilder> {
    private final MeasureBuilder m;
    private Integer pitch;
    private Integer velocity = 100;
    private double beats = 1.0;
    private Double startLocal = null; // local to measure
    private boolean tieToNext;

    NoteBuilder(MeasureBuilder m) { this.m = m; }

    public NoteBuilder pitch(int midi) { this.pitch = midi; return this; }
    public NoteBuilder pitch(String symbol) {
        this.pitch = Utils.noteToMidiPitch(symbol, m.pitchCtx);
        return this;
    }
    public NoteBuilder velocity(int vel) { this.velocity = TrackBuilder.clamp(vel,1,127); return this; }

    @Override public NoteBuilder beats(double beats) { this.beats = beats; return this; }
    public NoteBuilder for_(double beats) { return beats(beats); }    // alias
    public NoteBuilder dot() { this.beats *= 1.5; return this; }      // dotted
    public NoteBuilder tie() {
        this.tieToNext = true;
        return this;
    }


    @Override public NoteBuilder at(double startBeatInMeasure) { this.startLocal = startBeatInMeasure; return this; }

    @Override
    public MeasureBuilder add() {
        double start = (startLocal != null) ? startLocal : m.localCursor();
        NoteEventDto n = new NoteEventDto(
                pitch,
                null,
                velocity,
                start,
                beats,
                tieToNext
        );

        m.addEvent(n);
        if (startLocal == null) m.advance(beats); // advance only if not explicitly positioned
        return m;
    }
}