package pt.up.fe.els2025.engine;

import pt.up.fe.els2025.semanticModel.dto.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Structural & timing validator for the semantic model (DTOs).
 *
 * - Checks global config: PPQ, BPM, time signature.
 * - Checks tracks: channel/program ranges, drums on ch 9, measures present.
 * - Checks measures/events:
 *     * start >= 0, length > 0
 *     * (start + length) <= beatsPerMeasure  (warn if slightly over by epsilon)
 *     * velocity in 1..127 (notes)
 *     * pitch in 0..127 (notes); or pitches[] non-empty and all in range
 * - Optional musical safety:
 *     * overlapping same-pitch notes on same track (warn)
 *     * tieToNext continuity to next note of same pitch (warn/error)
 */
public final class Validator {

    private Validator() {}

    public static final class Result {
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        public List<String> errors()   { return Collections.unmodifiableList(errors); }
        public List<String> warnings() { return Collections.unmodifiableList(warnings); }

        public boolean ok()      { return errors.isEmpty(); }
        public boolean hasWarn() { return !warnings.isEmpty(); }

        private void err(String msg) { errors.add(msg); }
        private void warn(String msg) { warnings.add(msg); }

        public void throwIfErrors() {
            if (!ok()) {
                throw new IllegalStateException("Validation failed:\n" +
                        errors.stream().map(e -> " - " + e).collect(Collectors.joining("\n")));
            }
        }
    }

    /** Main entry. */
    public static Result validate(SequenceDto seq) {
        Result r = new Result();

        if (seq == null) {
            r.err("Sequence is null");
            return r;
        }

        // --- Global checks ---

        if (seq.bpm <= 0) {
            r.err("bpm must be > 0 (got " + seq.bpm + ")");
        }

        if (seq.timeSignatureDto == null) {
            r.err("timeSignature is missing");
        } else {
            int num = seq.timeSignatureDto.numerator;
            int den = seq.timeSignatureDto.denominator;
            if (num <= 0) r.err("timeSignature.numerator must be > 0 (got " + num + ")");
            if (!(den == 1 || den == 2 || den == 4 || den == 8 || den == 16 || den == 32 || den == 64)) {
                r.err("timeSignature.denominator must be a power-of-two note value (got " + den + ")");
            }
        }

        if (seq.tracks == null || seq.tracks.isEmpty()) {
            r.err("No tracks defined");
            return r;
        }

        // Precompute measure length in beats
        double beatsPerMeasure = 0;
        if (seq.timeSignatureDto != null) {
            beatsPerMeasure = seq.timeSignatureDto.numerator * (4.0 / seq.timeSignatureDto.denominator);
        }

        // --- Track-level checks ---
        for (int ti = 0; ti < seq.tracks.size(); ti++) {
            TrackDto t = seq.tracks.get(ti);
            String tPath = "track[" + ti + "]";

            if ( t.channel < 0 || t.channel > 15) {
                r.err(tPath + ": channel must be in 0..15 (got " + t.channel + ")");
            }

          if (t.program < -1 || t.program > 127) {
                r.err(tPath + ": program must be -1 (for drums) or 0..127 (got " + t.program + ")");
            }


            if (t.measures == null || t.measures.isEmpty()) {
                r.warn(tPath + ": has no measures");
                continue;
            }
            validateRepeats(r, t, tPath);
            validateMeasures(r, t, tPath, beatsPerMeasure);
        }

        return r;
    }

    private static void validateMeasures(Result r, TrackDto t, String tPath, double beatsPerMeasure) {
        final double tolerance = 1e-6;

        // For tie/overlap, track absolute note windows per pitch
        double measureOffset = 0.0;

        // Map<pitch, lastOffAbsolute> to catch overlaps and verify ties
        Map<Integer, Double> lastOffByPitch = new HashMap<>();
        // If a note had tieToNext=true, remember it to check the next segment
        Map<Integer, Double> tiePendingOffByPitch = new HashMap<>();

        for (int mi = 0; mi < t.measures.size(); mi++) {
            MeasureDto m = t.measures.get(mi);
            String mPath = tPath + ".measure[" + mi + "]";

            if (m.events == null || m.events.isEmpty()) {

                measureOffset += beatsPerMeasure;
                continue;
            }

            // Defensive local sort (in-measure)
            m.events.sort(Comparator
                    .comparingDouble(EventDto::getStart)
                    .thenComparingInt(e -> (e instanceof NoteEventDto nn) ? (nn.pitch() != null ? nn.pitch() : -1) : -1));

            for (int ei = 0; ei < m.events.size(); ei++) {
                EventDto e = m.events.get(ei);
                String ePath = mPath + ".event[" + ei + "]";

                if (e.getStart() < -tolerance) {
                    r.err(ePath + ": start < 0 inside measure (got " + e.getStart() + ")");
                }
                if (e.getLength() <= 0) {
                    r.err(ePath + ": length must be > 0 (got " + e.getLength() + ")");
                }
                double end = e.getStart() + e.getLength();

                if (end > beatsPerMeasure + tolerance) {
                    // hard error if it really exceeds omly need to warn if close
                    if (end > beatsPerMeasure + 1e-3) {
                        r.err(ePath + ": event end (" + end + ") exceeds measure length (" + beatsPerMeasure + ")");
                    } else {
                        r.warn(ePath + ": event end slightly exceeds measure by ~floating error (end=" + end + ")");
                    }
                }

                // Specific checks for notes
                if (e instanceof NoteEventDto n) {
                    List<Integer> pitches = toPitchListForValidation(n, r, ePath);
                    Integer vel = n.velocity();

                    if (vel == null) {
                        //r.warn(ePath + ": velocity is null (will default later)");
                    } else if (vel < 1 || vel > 127) {
                        r.err(ePath + ": velocity out of range 1..127 (got " + vel + ")");
                    }

                    double onAbs  = measureOffset + n.start();
                    double offAbs = measureOffset + n.start() + n.length();

                    for (int p : pitches) {
                        if (p < 0 || p > 127) {
                            r.err(ePath + ": pitch out of MIDI range 0..127 (got " + p + ")");
                            continue;
                        }
                        // overlap check for same pitch on same track
                        Double lastOff = lastOffByPitch.get(p);
                        if (lastOff != null && onAbs < lastOff - tolerance) {
                            r.warn(ePath + ": overlapping notes on same pitch " + p +
                                    " (prev off=" + lastOff + ", this on=" + onAbs + ")");
                        }
                        lastOffByPitch.put(p, offAbs);

                        // tie continuity check
                        if (Boolean.TRUE.equals(n.tieToNext())) {
                            tiePendingOffByPitch.put(p, offAbs);
                        } else {
                            // if a tie was pending, ensure continuity to this note (same pitch, onAbs == prev offAbs)
                            Double pending = tiePendingOffByPitch.remove(p);
                            if (pending != null && Math.abs(onAbs - pending) > 1e-3) {
                                r.warn(ePath + ": tie discontinuity for pitch " + p +
                                        " (expected on=" + pending + ", got on=" + onAbs + ")");
                            }
                        }
                    }
                }
            }

            measureOffset += beatsPerMeasure;
        }

        // open ties at the end of track
        if (!tiePendingOffByPitch.isEmpty()) {
            String pitches = tiePendingOffByPitch.keySet().stream().sorted()
                    .map(Object::toString).collect(Collectors.joining(", "));
            r.warn(tPath + ": tieToNext left open at end of track for pitches: " + pitches);
        }
    }


    private static void validateRepeats(Validator.Result r, TrackDto t, String tPath) {

        List<MeasureDto> ms = t.measures;
        if (ms == null || ms.isEmpty()) return;

        boolean inRepeat = false;          // repeat is open
        boolean seenEnd = false;           // is the repeat closed

        int openRepeatStartIndex = -1;     // index of current repeatStart
        int repeatTimes = 2;               // default times, overridden by repeatEnd.times if > 0
        Set<Integer> endings = new HashSet<>(); // all distinct endings (1,2,...) seen for this repeat

        for (int i = 0; i < ms.size(); i++) {
            MeasureDto m = ms.get(i);
            String mPath = tPath + ".measure[" + i + "]";

            boolean hasRepeat  = (m.repeat != null);
            boolean isStart    = hasRepeat && m.repeat.start;
            boolean isEnd      = hasRepeat && m.repeat.end;
            boolean hasEnding  = (m.ending > 0);

            // ---------------- repeatEnd checks ----------------
            if (isEnd) {
                if (!inRepeat) {
                    // end without start
                    r.err(mPath + ": repeatEnd appears but no repeatStart is open");
                } else {
                    seenEnd = true;
                    if (m.repeat.times <= 1) {
                        r.err(mPath + ": repeatBlock must repeat at least twice");
                    }
                    else {
                        repeatTimes = m.repeat.times;
                    }
                }
            }

            // ---------------- ending checks ----------------
            if (hasEnding) {
                if (!inRepeat) {
                    r.err(mPath + ": ending " + m.ending + " appears but we are not inside any repeat");
                } else if (!seenEnd) {
                    r.err(mPath + ": ending " + m.ending + " appears before the repeatEnd of its repeat");
                } else {
                    endings.add(m.ending);
                }
            }

            // ---------------- repeatStart checks ----------------
            if (isStart) {

                // If we were already in a repeat, opening another one is only allowed
                // if the previous repeat was fully closed *and* its endings are coherent.
                if (inRepeat) {
                    // Previous repeat never closed
                    if (!seenEnd) {
                        r.err(mPath + ": repeatStart appears, but previous repeat starting at measure " +
                                openRepeatStartIndex + " has no repeatEnd");
                    } else {
                        // Previous repeat had an end: check endings vs times
                        checkEndings(r, tPath, openRepeatStartIndex, repeatTimes, endings);

                        // If a repeatStart appears before the first ending 1 it should show error
                        if (!endings.contains(1) && repeatTimes > 1) {
                            r.err(mPath + ": repeatStart appears before an ending 1 of the previous repeat " +
                                    "(previous repeat starting at measure " + openRepeatStartIndex + ")");
                        }
                    }
                }

                // Start new repeat context
                inRepeat = true;
                seenEnd = false;
                openRepeatStartIndex = i;
                endings.clear();
                repeatTimes = (m.repeat.times > 0) ? m.repeat.times : 2;
            }
        }

        // ---------------- end-of-track consistency check ----------------
        if (inRepeat) {
            if (!seenEnd) {
                r.err(tPath + ": repeatStart at measure " + openRepeatStartIndex +
                        " has no matching repeatEnd");
            } else {
                // Check that times == number of endings
                checkEndings(r, tPath, openRepeatStartIndex, repeatTimes, endings);
            }
        }
    }

    private static void checkEndings(Result r, String tPath, int openRepeatStartIndex, int repeatTimes, Set<Integer> endings) {
        if (!endings.isEmpty()) {
            if (endings.size() != repeatTimes) {
                r.err(tPath + ": repeat from measure " + openRepeatStartIndex +
                        " has times=" + repeatTimes + " but found " +
                        endings.size() + " distinct endings " + endings);
            }
        } else {
            // No endings but multiple times specified
            if (repeatTimes > 1) {
                r.warn(tPath + ": repeat from measure " + openRepeatStartIndex +
                        " has times=" + repeatTimes + " but no endings were defined");
            }
        }
    }

    private static List<Integer> toPitchListForValidation(NoteEventDto n, Result r, String ePath) {
        if (n.pitches() != null && !n.pitches().isEmpty()) return n.pitches();
        if (n.pitch() != null) return List.of(n.pitch());
        r.err(ePath + ": note must have 'pitch' or non-empty 'pitches'");
        return List.of();
    }
}
