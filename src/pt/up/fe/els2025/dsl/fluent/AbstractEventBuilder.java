package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.dsl.fluent.MusicalEventBuilder;
import pt.up.fe.els2025.semanticModel.dto.EventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;

public abstract class AbstractEventBuilder<T extends AbstractEventBuilder<T>>
        implements MusicalEventBuilder<T> {

    protected final MeasureBuilder measure;
    protected final PitchContext pitchCtx;

    protected double beats = 1.0;
    protected Double startLocal = null;

    protected AbstractEventBuilder(MeasureBuilder measure, PitchContext pitchCtx) {
        this.measure = measure;
        this.pitchCtx = pitchCtx;
    }
    protected AbstractEventBuilder(MeasureBuilder measure) {
        this.measure = measure;
        this.pitchCtx = null;
    }

    @Override
    public T beats(double beats) {
        this.beats = beats;
        return (T) this;
    }

    @Override
    public T beats(String symbol) {
        if (symbol == null) {
            return (T) this;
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
                    return (T) this;
                }
            }
        }

        this.beats = base;
        return (T) this;
    }

    @Override
    public T for_(double beats) {
            return this.beats(beats);
    }

    @Override
    public T for_(String symbol) {
        return this.beats(symbol);
    }

    @Override
    public T at(double startBeat) {
        this.startLocal = startBeat;
        return (T) this;
    }

    @Override
    public MeasureBuilder add() {
        EventDto e = build();

        measure.addEvent(e);

        if (startLocal == null) {
            // advance only if position was not manually set
            measure.advance(beats);
        }

        return measure;
    }

    // Concrete builders override this:
    @Override
    public abstract EventDto build();


    public NoteBuilder note(int midi) {
        return add().note(midi);
    }

    public NoteBuilder note(String symbol) {
        return add().note(symbol);
    }

    public ChordBuilder chord(int... pitches) {return add().chord(pitches);}

    public ChordBuilder chord(String... symbols) {return add().chord(symbols);}

    public TripletBuilder triplet(int... pitches) {
        return add().triplet(pitches);
    }

    public TripletBuilder triplet(String... symbols) {
        return add().triplet(symbols);
    }

    public ArpeggioBuilder arpeggio(int... pitches) {
        return add().arpeggio(pitches);
    }

    public ArpeggioBuilder arpeggio(String... symbols) {
        return add().arpeggio(symbols);
    }

    public RestBuilder rest() {
        return add().rest();
    }

    public RestBuilder rest(double beats) { return add().rest(beats); }

    public TrackBuilder endMeasure() {
        return add().endMeasure();
    }
    public MeasureBuilder measure() {
        return endMeasure().measure();
    }
    public SequenceBuilder endTrack() {
        return endMeasure().endTrack();
    }
    public TrackBuilder track(String instrumentName) {
        return endTrack().track(instrumentName);
    }
    public TrackBuilder track() {
        return endTrack().track();
    }
    public SequenceDto buildSequence() {
        return endTrack().build();
    }


}
