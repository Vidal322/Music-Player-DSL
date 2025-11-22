package pt.up.fe.els2025.engine;

import pt.up.fe.els2025.semanticModel.dto.*;

import java.util.*;

    /**
     * Flattens a parsed SequenceDto (beats-based) into absolute MIDI ticks.
     * CP1: computes on/off ticks and handles tieToNext.
     * CP2: expands single-level repeats with 'start'/'end'/'times'.
     */
    public class Expander {

        private static int tpqn = 24;
        public static FlattenedSequence expand(SequenceDto seqDto) {

            int num = seqDto.timeSignatureDto.numerator;
            int den = seqDto.timeSignatureDto.denominator;

            double ticksPerBeat = tpqn * (4.0 / den);
            double beatsPerMeasure = num * (4.0 / den);

            FlattenedSequence flat = new FlattenedSequence();
            flat.ticksPerQuarterNote = tpqn;
            flat.bpm = seqDto.bpm;
            flat.timeSignatureDto = seqDto.timeSignatureDto;
            flat.tracks = new ArrayList<>();

            for (TrackDto t : seqDto.tracks) {
                FlattenedTrack ft = new FlattenedTrack();
                ft.channel = t.channel;
                ft.program = t.program;
                ft.notes = new ArrayList<>();

                if (t.measures != null && !t.measures.isEmpty()) {
                    expandTrack(t, ft, ticksPerBeat, beatsPerMeasure);
                }

                flat.tracks.add(ft);
            }

            return flat;
        }

        private static void expandTrack(TrackDto t,
                                             FlattenedTrack out,
                                             double ticksPerBeat,
                                             double beatsPerMeasure) {

            List<MeasureDto> measures = t.measures;
            List<MeasureDto> expanded = expandMeasures(measures);

            Map<Integer, OpenNote> open = new HashMap<>();
            double beatOffset = 0.0;

            for (MeasureDto m : expanded) {
                if (m.events == null) { beatOffset += beatsPerMeasure; continue; }

                for (EventDto ev : m.events) {
                    if (ev instanceof RestEventDto r) {
                        continue;
                    }

                    if (ev instanceof NoteEventDto n) {
                        List<Integer> pitches = toPitchList(n);
                        int velocity = n.velocity();
                        long on  = toTick(beatOffset + n.start(), ticksPerBeat);
                        long off = toTick(beatOffset + n.start() + n.length(), ticksPerBeat);

                        if (Boolean.TRUE.equals(n.tieToNext())) {
                            for (int p : pitches) {
                                open.computeIfAbsent(p, k -> new OpenNote(out.channel, p, velocity, on))
                                        .extendTo(off);
                            }
                        } else {
                            for (int p : pitches) {
                                OpenNote chain = open.remove(p);
                                if (chain != null) {
                                    chain.extendTo(off);
                                    out.notes.add(chain.build());
                                } else {
                                    out.notes.add(new FlattenedNote(out.channel, p, velocity, on, off));
                                }
                            }
                        }
                    }
                }
                beatOffset += beatsPerMeasure;
            }

            // Close any ties at end of track
            for (OpenNote chain : open.values()) {
                out.notes.add(chain.build());
            }
        }

        /* ================== Repeat expansion ================== */

        /**
         */
        private static List<MeasureDto> expandMeasures(List<MeasureDto> measures) {

            List<MeasureDto> out = new ArrayList<>();

            int i = 0;
            while (i < measures.size()) {

                MeasureDto m = measures.get(i);

                // Not inside a repeat
                if (!m.repeat.start) {
                    out.add(m);
                    i++;
                    continue;
                }


                int repeatStart = i;
                int repeatEnd = -1;
                int times = 2;

                int j = i + 1;
                while (j < measures.size()) {
                    MeasureDto mj = measures.get(j);
                    if (mj.repeat.end) {
                        repeatEnd = j;
                        if (mj.repeat.times > 0) {
                            times = mj.repeat.times;
                        }
                        break;
                    }
                    j++;
                }

                if (repeatEnd == -1) {
                    throw new IllegalStateException("Repeat start without a matching repeat end.");
                }

                List<MeasureDto> block = measures.subList(repeatStart, repeatEnd + 1);

                int k = repeatEnd + 1;
                List<MeasureDto> endings = new ArrayList<>();
                while (k < measures.size()) {
                    MeasureDto em = measures.get(k);
                    if (em.ending <= 0) {
                        break;
                    }
                    endings.add(em);
                    k++;
                }

                // ------------------------
                // Expansion pass by pass
                // ------------------------
                for (int pass = 1; pass <= times; pass++) {

                    out.addAll(block);

                    // Endings: only measures whose ending == current pass
                    for (MeasureDto em : endings) {
                        if (em.ending == pass) {
                            out.add(em);
                        }
                    }
                }

                // Continue AFTER the repeat and its endings
                i = k;
            }

            return out;
        }


        /* ================== Helpers ================== */

        private static List<Integer> toPitchList(NoteEventDto n) {
            if (n.pitches() != null && !n.pitches().isEmpty()) return n.pitches();
            if (n.pitch() != null) return List.of(n.pitch());
            throw new IllegalArgumentException("Note event must have 'pitch' or 'pitches'.");
        }

        private static long toTick(double beats, double ticksPerBeat) {
            return Math.round(beats * ticksPerBeat);
        }

        /** Builder for tied notes across multiple segments of same pitch */
        private static final class OpenNote {
            final int channel, pitch, velocity;
            final long onTick;
            long offTick;

            OpenNote(int channel, int pitch, int velocity, long onTick) {
                this.channel = channel;
                this.pitch = pitch;
                this.velocity = velocity;
                this.onTick = onTick;
                this.offTick = onTick;
            }

            void extendTo(long newOff) { this.offTick = Math.max(this.offTick, newOff); }

            FlattenedNote build() { return new FlattenedNote(channel, pitch, velocity, onTick, offTick); }
        }
}
