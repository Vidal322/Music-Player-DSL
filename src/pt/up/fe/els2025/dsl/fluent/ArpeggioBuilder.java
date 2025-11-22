package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class ArpeggioBuilder implements MusicalEventBuilder<ArpeggioBuilder> {

    private final MeasureBuilder m;
    private final PitchContext pitchCtx;
    private int[] pitches = new int[0];
    private int velocity;
    private double beats = 1.0;
    private Double startLocal = null;
    private boolean tieToNext = false;
    private double gap = 0.1;

    ArpeggioBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        this.m = m;
        this.pitchCtx = pitchCtx;
        this.velocity = m.velocity;
    }

    public ArpeggioBuilder pitches(int... midi) {
        this.pitches = midi;
        return this;
    }

    public ArpeggioBuilder pitches(String... symbols) {
        int[] pitches = new int[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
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

    @Override
    public ArpeggioBuilder beats(double beats) {
        this.beats = beats;
        return this;
    }

    public ArpeggioBuilder beats(String symbol) {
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

    @Override
    public ArpeggioBuilder at(double startBeatInMeasure) {
        this.startLocal = startBeatInMeasure;
        return this;
    }

    public ArpeggioBuilder gap(double gapInBeats) {
        this.gap = gapInBeats;
        return this;
    }

    @Override
    public NoteEventDto build() {
        double start = (startLocal != null) ? startLocal : m.localCursor();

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
        double currentStart = (startLocal != null) ? startLocal : m.localCursor();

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

            m.addEvent(n);
        }

        if (startLocal == null) {
            m.advance(beats);
        }
        return m;
    }

    // ======= Aliases ========
    public ArpeggioBuilder for_(double beats) {
        return beats(beats);
    }
}
