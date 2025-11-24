package pt.up.fe.els2025.dsl.fluent;

import java.util.ArrayList;
import java.util.Comparator;

import pt.up.fe.els2025.semanticModel.dto.EventDto;
import pt.up.fe.els2025.semanticModel.dto.MeasureDto;
import pt.up.fe.els2025.semanticModel.dto.NoteEventDto;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;
import pt.up.fe.els2025.semanticModel.dto.RepeatDto;

public final class MeasureBuilder extends AbstractGroupBuilder<MeasureBuilder>
        implements Builder<MeasureDto> {

    private final TrackBuilder track;
    // local position inside this measure
    private double localCursor = 0.0;
    private final ArrayList<EventDto> events = new ArrayList<>();
    private final RepeatDto repeat = new RepeatDto();
    private int ending = 0;

    MeasureBuilder(TrackBuilder track, PitchContext pitchCtx, int velocity) {
        super(pitchCtx, velocity);
        this.track = track;
    }


    /* ===== Event factories ===== */
    public NoteBuilder note(int midi) {
        return new NoteBuilder(this, pitchCtx).pitch(midi);
    }

    public NoteBuilder note(String symbol) {
        return new NoteBuilder(this, pitchCtx).pitch(symbol);
    }

    public ChordBuilder chord(int... pitches) {
        return new ChordBuilder(this, pitchCtx).pitches(pitches);
    }

    public ChordBuilder chord(String... symbols) {
        return new ChordBuilder(this, pitchCtx).pitches(symbols);
    }

    public TripletBuilder triplet(int... pitches) {
        return new TripletBuilder(this, pitchCtx).pitches(pitches);
    }

    public TripletBuilder triplet(String... symbols) {
        return new TripletBuilder(this, pitchCtx).pitches(symbols);
    }

    public ArpeggioBuilder arpeggio(int... pitches) {
        return new ArpeggioBuilder(this, pitchCtx).pitches(pitches);
    }

    public ArpeggioBuilder arpeggio(String... symbols) {
        return new ArpeggioBuilder(this, pitchCtx).pitches(symbols);
    }

    public RestBuilder rest() {
        return new RestBuilder(this);
    }

    public RestBuilder rest(double beats) {
        return new RestBuilder(this).beats(beats);
    }

    /* ==== Repetitions ===== */
    public MeasureBuilder ending(int n) {
        this.ending = n;
        return this;
    }

    public MeasureBuilder firstEnding() {
        return ending(1);
    }

    public MeasureBuilder secondEnding() {
        return ending(2);
    }

    public MeasureBuilder repeatStart() {
        this.repeat.start = true;
        return this;
    }

    public MeasureBuilder repeatEnd(int times) {
        this.repeat.end = true;
        this.repeat.times = times;
        return this;
    }

    /* ===== Internals used by event builders ===== */
    void addEvent(EventDto e) {
        this.events.add(e);
    }

    /**
     * Advance both local and parent absolute cursors.
     */
    void advance(double beats) {
        localCursor += beats;
        track.advanceCursor(beats); // keeps absolute cursor and bar windows in sync
    }

    double localCursor() {
        return localCursor;
    }

    /**
     * Place event start (local) and adjust parent bar windows if we overflow.
     */
    double toLocalStart(double requestedLocalStart) {
        // If user schedules beyond current measure, advance parent to next measures as needed
        while (requestedLocalStart > track.barWindowEnd()) {
            track.rollToNextBar();
        }
        return requestedLocalStart;
    }

    @Override
    public MeasureDto build() {
        this.events.sort(Comparator
                .comparingDouble(EventDto::getStart)
                .thenComparingInt(e -> (e instanceof NoteEventDto n) ? (n.pitch() != null ? n.pitch() : -1) : -1));

        MeasureDto out = new MeasureDto(
                this.repeat,
                this.ending,
                this.events
        );
        return out;
    }

    /* ===== Close this measure and return to track ===== */
    public TrackBuilder endMeasure() {
        // Sort events
        MeasureDto out = build();
        track.addMeasure(out);
        return track;
    }

    public MeasureBuilder measure() {
        return endMeasure().measure();
    }

    /* ===== Aliases ===== */
    public NoteBuilder play(String symbol) {
        return note(symbol);
    }

    public NoteBuilder play(int midi) {
        return note(midi);
    }

    public ChordBuilder play(String... symbols) {
        return chord(symbols);
    }

    public ChordBuilder play(int... pitches) {
        return chord(pitches);
    }
}
