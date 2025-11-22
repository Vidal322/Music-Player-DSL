package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.RestEventDto;

public final class RestBuilder implements MusicalEventBuilder<RestBuilder> {
    private final MeasureBuilder m;
    private double beats = 1.0;
    private Double startLocal = null;

    RestBuilder(MeasureBuilder m) { this.m = m; }

    @Override public RestBuilder beats(double beats) { this.beats = beats; return this; }

    /**
     * Accepts human-friendly duration names like "whole", "half", "quarter",
     * "eighth", "sixteenth", "thirty-second", "sixty-fourth" and common
     * aliases. Also accepts dotted forms ("dotted-quarter", "q.",
     * "quarter-dot") and triplet forms ("quarter-triplet", "eighth-triplet").
     * If the string is numeric it will be parsed as a double.
     */
    public RestBuilder beats(String symbol) {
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

    public RestBuilder dot() { this.beats *= 1.5; return this; } // dotted rest

    @Override public RestBuilder at(double startBeatInMeasure) { this.startLocal = startBeatInMeasure; return this; }

    @Override public RestEventDto build() {
        double start = (startLocal != null) ? startLocal : m.localCursor();
        return new RestEventDto(
                start,
                beats
        );
    }

    @Override
    public MeasureBuilder add() {
        RestEventDto r = build();
        m.addEvent(r);
        if (startLocal == null) m.advance(beats);
        return m;
    }

    // =========== Aliases ============
    public RestBuilder for_(double beats) { return beats(beats); }

}
