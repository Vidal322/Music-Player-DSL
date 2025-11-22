package pt.up.fe.els2025.dsl.fluent;

import pt.up.fe.els2025.semanticModel.dto.KeySignatureMap;
import pt.up.fe.els2025.semanticModel.dto.PitchContext;

import java.util.Set;

abstract class AbstractGroupBuilder<B extends AbstractGroupBuilder<B>> {

    protected final PitchContext pitchCtx;
    protected int velocity;

    protected AbstractGroupBuilder(PitchContext pitchCtx, int velocity) {
        this.pitchCtx = pitchCtx;
        this.velocity = velocity;
    }

    /** Fluent setter shared by Sequence/Track/Measure builders. (We called it groupBuilders) */
    public B key(String key) {
        if (!KeySignatureMap.KEY_SHARPS.containsKey(key) && !KeySignatureMap.KEY_FLATS.containsKey(key)) {
            throw new IllegalArgumentException("Unknown key: " + key);
        }
        Set<String> sharps = KeySignatureMap.KEY_SHARPS.get(key);
        Set<String> flats  = KeySignatureMap.KEY_FLATS.get(key);
        this.pitchCtx.setKey(sharps, flats);
        return self();
    }

    /** Fluent setter shared by Sequence/Track/Measure builders. */
    public B baseOctave(int octave) {
        this.pitchCtx.setOctave(octave);
        return self();
    }

    /** Fluent setter shared by Sequence/Track/Measure builders. */
    public B velocity(int vel) {
        this.velocity = pt.up.fe.els2025.utils.Utils.clamp(vel, 1, 127);
        return self();
    }

    /** Each subclass returns `this` with the right type. */
    protected B self() { return (B) this; }
}
