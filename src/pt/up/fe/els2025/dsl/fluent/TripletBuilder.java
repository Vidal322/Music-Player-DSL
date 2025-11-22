package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.List;

import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.utils.Utils;

public final class TripletBuilder implements MusicalEventBuilder<TripletBuilder> {

    private final MeasureBuilder m;
    private final PitchContext pitchCtx;
    private int[] pitches = new int[0];
    private int velocity;
    private double beats = 1.0;
    private Double startLocal = null;
    private boolean tieToNext = false;

    TripletBuilder(MeasureBuilder m, PitchContext pitchCtx) {
        this.m = m;
        this.pitchCtx = pitchCtx;
        this.velocity = m.velocity;
    }

    public TripletBuilder pitches(int... midi) {
        this.pitches = midi;
        return this;
    }

    public TripletBuilder pitches(String... symbols) {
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
    public TripletBuilder beats(double beats) {
        this.beats = beats;
        return this;
    }

    public TripletBuilder beats(String symbol) {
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
    public TripletBuilder at(double startBeatInMeasure) {
        this.startLocal = startBeatInMeasure;
        return this;
    }

    @Override
    public NoteEventDto build() {
        double tripletDuration = (beats * 2.0) / 3.0;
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
                tripletDuration,
                tieToNext
        );
    }

    @Override
    public MeasureBuilder add() {
        // Triplet: 3 notes in time of 2 beats.
        // Ttriplet duration = beats * 2.
        // Note duration = (beats * 2) / 3.

        double totalDuration = beats * 2.0;
        double noteDuration = totalDuration / 3.0;

        double currentStart = (startLocal != null) ? startLocal : m.localCursor();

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

            m.addEvent(n);
            currentStart += noteDuration;
        }

        if (startLocal == null) {
            m.advance(totalDuration);
        }
        return m;
    }

    // ======= Aliases ========
    public TripletBuilder for_(double beats) {
        return beats(beats);
    }

}
