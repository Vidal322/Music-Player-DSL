package pt.up.fe.els2025.semanticModel.dto;

import java.util.Set;

/**
 * Represents the harmonic and octave context used for interpreting
 * symbolic note names (e.g., "F#", "Bb+1") into MIDI pitches.
 *
 *
 */
public class PitchContext {
    int baseOctave;
    Set<String> keySharps;
    Set<String> keyFlats;

    public PitchContext(int octave, Set<String> keySharps, Set<String> keyFlats){
        this.baseOctave = octave;
        this.keySharps = keySharps;
        this.keyFlats = keyFlats;
    }

    public void setKey(Set<String> keySharps, Set<String> keyFlats) {
        this.keySharps = keySharps;
        this.keyFlats = keyFlats;
    }

    public void setOctave(int baseOctave) {
        this.baseOctave = baseOctave;
    }

    public int getBaseOctave() {
        return baseOctave;
    }
    public Set<String> getKeySharps() {
        return keySharps;
    }
    public Set<String> getKeyFlats() {
        return keyFlats;
    }
}
