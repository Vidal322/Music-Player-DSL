package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class ChordBuilder implements MusicalEventBuilder<ChordBuilder> {

    private final MeasureBuilder m;
    private final PitchContext pitchCtx;
    private int[] pitches = new int[0];
    private int velocity;
    private double beats = 1.0;
    private Double startLocal = null;
    private boolean tieToNext = false;

    ChordBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        this.m = m;
        this.pitchCtx = pitchCtx;
        this.velocity = m.velocity;
    }

    public ChordBuilder pitches(int... midi) {
        this.pitches = midi;
        return this;
    }

    public ChordBuilder pitches(String... symbols) {
        int[] pitches = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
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

    @Override
    public ChordBuilder beats(double beats) {
        this.beats = beats;
        return this;
    }

    public ChordBuilder beats(String symbol) {
        if (symbol == null) {
            return this;
        }
        String s = symbol.toLowerCase(java.util.Locale.ROOT).trim();
        s = s.replaceAll("[_\\s]+", "-"); // normalize spaces/underscores to hyphen

        double base;
        switch (s) {
            case "whole", "w", "semibreve", "whole-note" ->
                base = 4.0;
            case "half", "h", "minim", "half-note" ->
                base = 2.0;
            case "quarter", "q", "crotchet", "quarter-note" ->
                base = 1.0;
            case "eighth", "e", "quaver", "eighth-note" ->
                base = 0.5;
            case "sixteenth", "16th", "sixteenth-note", "semiquaver" ->
                base = 0.25;
            case "thirty-second", "32nd", "thirtysecond", "thirty-second-note" ->
                base = 0.125;
            default -> {
                // try parsing a numeric string (e.g., "0.5", "1.5")
                try {
                    base = Double.parseDouble(symbol);
                } catch (NumberFormatException ex) {
                    // fallback: leave beats unchanged
                    return this;
                }
            }
        }

        this.beats = base;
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
        double start = (startLocal != null) ? startLocal : m.localCursor();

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
        m.addEvent(n);

        if (startLocal == null) {
            m.advance(beats);
        }
        return m;
    }

    // ======= Aliases ========
    public ChordBuilder for_(double beats) {
        return beats(beats);
    }

}
