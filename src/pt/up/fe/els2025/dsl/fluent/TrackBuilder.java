package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.*;
import pt.up.fe.els2025.utils.Utils;

import javax.sound.midi.Track;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class TrackBuilder {


    final SequenceBuilder parent;
    final TrackDto out = new TrackDto();

    final double beatsPerMeasure;

    double cursorBeat = 0.0;   // absolute
    double barStartBeat = 0.0; // absolute start of current bar
    int defaultVelocity = 100;

    final PitchContext pitchCtx;
    String instrumentName = "Piano";

    // collected measures
    final List<MeasureDto> measures = new ArrayList<>();

    TrackBuilder(SequenceBuilder parent, int channel, int baseOctave,
                 Set<String> keySharps, Set<String> keyFlats, String keyName) {
        this.parent = parent;
        this.out.channel = channel;
        this.out.program = 0; // set via instrument()
        this.beatsPerMeasure = parent.beatsPerMeasure();
        this.pitchCtx = new PitchContext(baseOctave, keySharps, keyFlats);
    }

    /* ========= configuration ========= */

    public TrackBuilder instrument(String name) {
        var info = InstrumentMap.INSTRUMENTS.get(name);
        if (info == null) throw new IllegalArgumentException("Unknown instrument: " + name);
        this.instrumentName = name;
        this.out.channel = info.channel;
        this.out.program = info.program;
        return this;
    }

    public TrackBuilder defaultVelocity(int vel) {
        this.defaultVelocity = clamp(vel, 1, 127);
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
        return new MeasureBuilder(this);
    }

    void addMeasure(MeasureDto m) {
        measures.add(m);
    }

    public SequenceBuilder endTrack() {
        out.measures = measures;
        return parent.addTrack(out);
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

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}

