package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.KeySignatureMap;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;

public final class Music {
    private static final String defaultKey = "C";
    private static final int defaultBaseOctave = 4;
    private static final int defaultVelocity = 100;

    private Music() {}


    public static SequenceBuilder sequence() {
        PitchContext pitchCtx = new PitchContext(defaultBaseOctave, KeySignatureMap.KEY_SHARPS.get(defaultKey),
                KeySignatureMap.KEY_FLATS.get(defaultKey));
        return new SequenceBuilder(pitchCtx, defaultVelocity);
    }
}
