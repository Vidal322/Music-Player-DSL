package pt.up.fe.els2025.semanticModel.dto;

import java.util.Set;

/**
 * Represents the harmonic and octave context used for interpreting
 * symbolic note names (e.g., "F#", "Bb+1") into MIDI pitches.
 *
 * This object is immutable and passed to utilities such as
 * pt.up.fe.els2025.utils.Utils.noteToMidiPitch().
 */
public record PitchContext(
        int baseOctave,
        Set<String> keySharps,
        Set<String> keyFlats
) {
    public PitchContext {
        if (baseOctave < 0 || baseOctave > 9)
            throw new IllegalArgumentException("Invalid baseOctave: " + baseOctave + " (must be 0–9)");
    }
}
