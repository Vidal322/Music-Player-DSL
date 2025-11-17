package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;

import java.util.Comparator;

public final class MeasureBuilder {

    private final TrackBuilder track;
    private final MeasureDto out;
    private final PitchContext pitchCtx;
    private int velocity;
    // local position inside this measure
    private double localCursor = 0.0;

    MeasureBuilder(TrackBuilder track, PitchContext pitchCtx, int velocity) {
        this.track = track;
        this.out = new MeasureDto();
        this.velocity = velocity;
        this.pitchCtx = pitchCtx;
    }

    // =============  Default Setters ===========

    public MeasureBuilder velocity(int velocity) {
        this.velocity = velocity;
        return this;
    }

    public MeasureBuilder key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.pitchCtx.setKey(
                KeySignatureMap.KEY_SHARPS.get(key),
                KeySignatureMap.KEY_FLATS.get(key)
        );
        return this;
    }

    public MeasureBuilder baseOctave(int baseOctave) {
        this.pitchCtx.setOctave(baseOctave);
        return this;
    }


    /* ===== Event factories ===== */

    public NoteBuilder note(int midi) { return new NoteBuilder(this, pitchCtx).pitch(midi).velocity(this.velocity); }

    public NoteBuilder note(String symbol) {
        return new NoteBuilder(this, pitchCtx).pitch(symbol).velocity(this.velocity);
    }

    public ChordBuilder chord(int... pitches) {
        return new ChordBuilder(this, pitchCtx).pitches(pitches).velocity(this.velocity);
    }

    public ChordBuilder chord(String... symbols) {
        return new ChordBuilder(this, pitchCtx).pitches(symbols).velocity(this.velocity);
    }

    public RestBuilder rest() { return new RestBuilder(this); }
    public RestBuilder rest(double beats) { return new RestBuilder(this).beats(beats); }


    /* ===== Internals used by event builders ===== */

    void addEvent(EventDto e) {
        out.events.add(e);
    }

    /** Advance both local and parent absolute cursors. */
    void advance(double beats) {
        localCursor += beats;
        track.advanceCursor(beats); // keeps absolute cursor and bar windows in sync
    }

    double localCursor() { return localCursor; }

    /** Place event start (local) and adjust parent bar windows if we overflow. */
    double toLocalStart(double requestedLocalStart) {
        // If user schedules beyond current measure, advance parent to next measures as needed
        while (requestedLocalStart > track.barWindowEnd()) {
            track.rollToNextBar();
        }
        return requestedLocalStart;
    }

    /* ===== Close this measure and return to track ===== */

    public TrackBuilder endMeasure() {
        // Sort events
        out.events.sort(Comparator
                .comparingDouble(EventDto::getStart)
                .thenComparingInt(e -> (e instanceof NoteEventDto n) ? (n.pitch() != null ? n.pitch() : -1) : -1));

        track.addMeasure(out);
        return track;
    }

    /* ===== Aliases ===== */
    public NoteBuilder play(String symbol) { return note(symbol); }
    public NoteBuilder play(int midi) { return note(midi); }
    public ChordBuilder play(String... symbols) { return chord(symbols); }
    public ChordBuilder play(int... pitches) { return chord(pitches); }
}

