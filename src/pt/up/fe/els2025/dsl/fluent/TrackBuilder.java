package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;
import pt.up.fe.els2025.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class TrackBuilder extends AbstractGroupBuilder<TrackBuilder>
                          implements Builder<TrackDto> {


    final SequenceBuilder parent;

    private int program;
    private int channel;
    private String instrumentName;
    final double beatsPerMeasure;

    double cursorBeat = 0.0;   // absolute
    double barStartBeat = 0.0; // absolute start of current bar


    // collected measures
    final List<MeasureDto> measures = new ArrayList<>();

    TrackBuilder(SequenceBuilder parent, PitchContext pitchCtx, int velocity) {
        super(pitchCtx, velocity);
        this.parent = parent;
        this.beatsPerMeasure = parent.beatsPerMeasure();
    }

    /* ========= configuration ========= */

    public TrackBuilder instrument(String name) {
        var info = InstrumentMap.INSTRUMENTS.get(name);
        if (info == null) throw new IllegalArgumentException("Unknown instrument: " + name);
        this.instrumentName = name;
        this.channel = info.channel;
        this.program = info.program;
        return this;
    }

    public TrackBuilder velocity(int vel) {
        this.velocity = Utils.clamp(vel, 1, 127);
        return this;
    }

    public TrackBuilder key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key))
            throw new IllegalArgumentException("Unknown key: " + key);
        this.pitchCtx.setKey(
                KeySignatureMap.KEY_SHARPS.get(key),
                KeySignatureMap.KEY_FLATS.get(key)
        );
        return this;
    }

    public TrackBuilder baseOctave(int octave) {
        this.pitchCtx.setOctave(octave);
        return this;
    }

    /* ========= measure lifecycle ========= */

    /**
     * Start a new measure. If we are mid-bar, snap to the next bar boundary first.
     */
    public MeasureBuilder measure() {
        double inBar = cursorBeat - barStartBeat;
        if (inBar > 0) {
            double toNext = Math.ceil(inBar / beatsPerMeasure) * beatsPerMeasure - inBar;
            advanceCursor(toNext);
        }
        barStartBeat = cursorBeat;  // we're on a bar line now
        return new MeasureBuilder(this, this.pitchCtx, this.velocity);
    }

    public TrackDto build() {
        final TrackDto out = new TrackDto(
                instrumentName,
                channel,
                program,
                measures
        );
        return out;
    }

    void addMeasure(MeasureDto m) {
        measures.add(m);
    }

    public SequenceBuilder endTrack() {
        TrackDto out = build();
        return parent.addTrack(out);
    }

    public TrackBuilder track(String instrumentName) {
        return endTrack().track(instrumentName);
    }

    /* ========= timing helpers used by MeasureBuilder ========= */

    void advanceCursor(double beats) {
        cursorBeat += beats;
        // roll the bar window forward if we crossed it
        while (cursorBeat > barStartBeat + beatsPerMeasure) {
            barStartBeat += beatsPerMeasure;
        }
    }

    double barWindowEnd() {
        return barStartBeat + beatsPerMeasure;
    }

    void rollToNextBar() {
        barStartBeat += beatsPerMeasure;
    }

}

