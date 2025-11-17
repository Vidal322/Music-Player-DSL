package pt.up.fe.els2025.utils;

import pt.up.fe.els2025.semanticModel.dto.PitchContext;

import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Utils {

    private Utils() {}

    private static final Map<String, Integer> NOTE_OFFSETS = Map.ofEntries(
            Map.entry("C", 0), Map.entry("C#", 1), Map.entry("Db", 1),
            Map.entry("D", 2), Map.entry("D#", 3), Map.entry("Eb", 3),
            Map.entry("E", 4), Map.entry("F", 5), Map.entry("F#", 6),
            Map.entry("Gb", 6), Map.entry("G", 7), Map.entry("G#", 8),
            Map.entry("Ab", 8), Map.entry("A", 9), Map.entry("A#", 10),
            Map.entry("Bb", 10), Map.entry("B", 11)
    );

    private static final Pattern NOTE_PATTERN = Pattern.compile("(=)?([A-G](?:#|b)?)([+-]?)(\\d*)");

    /**
     * Convert a note symbol (e.g., "C4", "F#5", "Bb-1", "=F4") into MIDI pitch (0–127),
     * given a base octave and key signature accidentals.
     *
     * Rules:
     * - If symbol starts with '=', key signature is ignored (naturalize).
     * - If symbol has explicit #/b, key signature is ignored for that note letter.
     * - Octave with digits → absolute (C4 = 60, computed as 12*(oct+1)+pc).
     * - Octave with +n/-n → relative to baseOctave.
     * - No octave → use baseOctave.
     */
    public static int noteToMidiPitch(String symbol, int baseOctave,
                                      Set<String> keySharps, Set<String> keyFlats) {

        Matcher m = NOTE_PATTERN.matcher(symbol);
        if (!m.matches()) {
            throw new IllegalArgumentException("Invalid note: " + symbol);
        }

        boolean ignoreKey = m.group(1) != null;
        String rawName = m.group(2);          // e.g., "F#", "Eb", "c", "g#"
        String sign = m.group(3);             // "", "+" or "-"
        String digits = m.group(4);           // "", "4", "1", etc.

        // Normalize name: uppercase letter + accidental
        char L = Character.toUpperCase(rawName.charAt(0));
        String acc = rawName.length() > 1 ? rawName.substring(1) : "";
        String name = switch (acc) {
            case "#" -> L + "#";
            case "b", "B" -> L + "b";
            default -> String.valueOf(L);
        };

        Integer pc = NOTE_OFFSETS.get(name);
        if (pc == null) {
            throw new IllegalArgumentException("Unknown pitch name: " + rawName);
        }

        // Apply key signature only if there is NO explicit accidental and NO '='
        if (!ignoreKey && acc.isEmpty()) {
            String baseLetter = String.valueOf(L); // "C","D",...
            if (keySharps != null && keySharps.contains(baseLetter)) pc += 1;
            else if (keyFlats != null && keyFlats.contains(baseLetter)) pc -= 1;

            // wrap pc to [0..11]
            pc = ((pc % 12) + 12) % 12;
        }

        // Octave math: C4 = 60 = 12*(4+1)+0
        int octave = baseOctave; // base reference
        if (sign.isEmpty()) {
            if (!digits.isEmpty()) {
                // absolute
                octave = Integer.parseInt(digits);
            }
        } else {
            // relative (+/-)
            if (digits.isEmpty()) {
                throw new IllegalArgumentException("Relative octave requires a number: " + symbol);
            }
            octave = baseOctave + Integer.parseInt(sign + digits);
        }

        int midi = 12 * (octave + 1) + pc;
        if (midi < 0 || midi > 127) {
            throw new IllegalArgumentException("MIDI pitch out of range (0–127): " + midi + " from " + symbol);
        }
        return midi;
    }

    public static int noteToMidiPitch(String symbol, PitchContext context) {
        return noteToMidiPitch(symbol, context.getBaseOctave(), context.getKeySharps(), context.getKeyFlats());
    }

    public static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}

