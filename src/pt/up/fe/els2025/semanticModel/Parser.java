package pt.up.fe.els2025.semanticModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;
import pt.up.fe.els2025.semanticModel.dto.*;

import static pt.up.fe.els2025.semanticModel.dto.KeySignatureMap.*;

public final class Parser {

    private Parser() {}

    private static double defaultNoteDuration = 1.0;
    private static int defaultVelocity = 80;
    private static int defaultOctave = 4;
    private static String defaultKeySignature = "C";
    private static Set<String> keySharps = null;
    private static Set<String> keyFlats = null;

    private static final Pattern NOTE_PATTERN = Pattern.compile(
        "([A-G](?:#|b)?[+-]?\\d*|R)" +   // pitch or rest
        "(?::(\\d+(?:/\\d+)?)(\\.)?)?" + // optional duration + optional dot
        "(?:@(\\d{1,3}))?"                // optional velocity
    );
    

    public static SequenceDto parse(Path path) {
        try {
            String text = Files.readString(path);
            return parse(text);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + path, e);
        }
    }

    public static SequenceDto parse(String json) {
        JSONObject root = new JSONObject(json);
        JSONObject seq = root.getJSONObject("sequence");

        SequenceDto seqDto = new SequenceDto();
        seqDto.bpm = seq.getInt("bpm");
        seqDto.timeSignatureDto = parseTimeSignature(seq.get("timeSignature"));

        JSONArray tracks = seq.getJSONArray("tracks");
        seqDto.tracks = parseTracks(tracks);

        return seqDto;
    }

    private static List<TrackDto> parseTracks(JSONArray tracks) {
        List<TrackDto> trackDtos = new ArrayList<>();
        for (int i = 0; i < tracks.length(); i++) {
            JSONObject track = tracks.getJSONObject(i);
            trackDtos.add(parseTrack(track));
        }
        return trackDtos;
    }

    private static TrackDto parseTrack(JSONObject t) {
        TrackDto track = new TrackDto();
        // Get channel and program from the name of the instrument
        track.instrument = t.optString("instrument", "Piano");
        InstrumentMap.InstrumentInfo instrumentInfo = InstrumentMap.INSTRUMENTS.get(track.instrument);

        if (instrumentInfo == null) throw new IllegalArgumentException("Unknown instrument: " + track.instrument);
        track.channel = instrumentInfo.channel;
        track.program = instrumentInfo.program;

        // Default Global Values
        defaultOctave = t.optInt("defaultOctave", 4);
        defaultNoteDuration = t.optDouble("defaultNoteDuration", 1.0);
        defaultVelocity = t.optInt("defaultVelocity", 80);
        defaultKeySignature = t.optString("defaultKeySignature", defaultKeySignature);

        // get key signature
        keySharps = KeySignatureMap.KEY_SHARPS.get(defaultKeySignature);
        keyFlats = KeySignatureMap.KEY_FLATS.get(defaultKeySignature);

        // Validate defaults
        if (defaultVelocity < 1 || defaultVelocity > 127)
            throw new IllegalArgumentException("Invalid defaultVelocity: " + defaultVelocity + " (must be 1-127)");

        if (defaultOctave < 0 || defaultOctave > 9)
            throw new IllegalArgumentException("Invalid defaultOctave: " + defaultOctave + " (must be 0-9)");

        if (defaultNoteDuration <= 0)
            throw new IllegalArgumentException("Invalid defaultNoteDuration: " + defaultNoteDuration + " (must be > 0)");

        if (keySharps == null && keyFlats == null)
            throw new IllegalArgumentException("Unknown key signature: " + defaultKeySignature +
                    ". Valid keys are: " + validKeyList());


        if (t.has("notes")) {
            track.measures = parseMeasures(t.getJSONArray("notes")); // TODO -> naming is scuffed
        }



        return track;
    }

    private static TimeSignatureDto parseTimeSignature(Object ts) {
        if (ts instanceof String s) {
            String[] parts = s.split("/");
            if (parts.length != 2) throw new IllegalArgumentException("Invalid timeSignature: " + s);
            return new TimeSignatureDto(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        } else if (ts instanceof JSONObject obj) {
            return new TimeSignatureDto(obj.getInt("numerator"), obj.getInt("denominator"));
        } else {
            throw new IllegalArgumentException("timeSignature must be \"N/D\" or {numerator,denominator}");
        }
    }

    private static List<MeasureDto> parseMeasures(JSONArray notesArray) { // TODO -> change when config file supports measures
        List<MeasureDto> measures = new ArrayList<>();
    
        // Create one measure containing all notes for now
        MeasureDto measure = new MeasureDto();
        measure.events = new ArrayList<>();
    
        double start = 0.0;
        for (int i = 0; i < notesArray.length(); i++) {
            String noteSpec = notesArray.getString(i);
            List<EventDto> events = parseEvents(noteSpec, start);
    
            // Add all events (notes/rests)
            measure.events.addAll(events);
    
            // Advance time by the longest duration among notes in this "chord"
            double maxLen = events.stream().mapToDouble(EventDto::getLength).max().orElse(0.25);
            start += maxLen;
        }
    
        measures.add(measure);
        return measures;
    }

    private static List<EventDto> parseEvents(String input, double start) {
        List<EventDto> events = new ArrayList<>();

        // Split chords like "C4&E4&G4:1/2@90"
        String[] parts = input.split("\\s*&\\s*");

        for (String part : parts) {
            Matcher m = NOTE_PATTERN.matcher(part.trim());
            if (!m.matches()) continue;

            String symbol = m.group(1);
            String durStr = m.group(2);
            boolean dot = m.group(3) != null;
            String velStr = m.group(4);

            double duration = parseDuration(durStr, dot);
            int velocity = (velStr != null) ? Integer.parseInt(velStr) : defaultVelocity;

            if (symbol.equalsIgnoreCase("R")) {
                RestEventDto rest = new RestEventDto();
                rest.start = start;
                rest.length = duration;
                events.add(rest);
            } else {
                NoteEventDto note = new NoteEventDto();
                note.pitch = noteToMidiPitch(symbol);
                note.velocity = velocity;
                note.start = start;
                note.length = duration;
                events.add(note);
            }
        }

        return events;
    }

    private static double parseDuration(String durStr, boolean dot) {
        if (durStr == null) return defaultNoteDuration;
        double dur;
        if (durStr.contains("/")) {
            String[] parts = durStr.split("/");
            dur = Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
        } else {
            dur = Double.parseDouble(durStr);
        }
    
        if (dot) dur *= 1.5; // add half of the duration
        return dur;
    }

    /**
     *  Key with number -> Absolute octave
     *  Key with +/- and number -> Relative to base Octave
     *
     *
     * @param note
     * @return returns the pitch value of the note
     */
    private static int noteToMidiPitch(String note) {
        int baseOctave = defaultOctave;
        var noteOffsets = Map.ofEntries(
            Map.entry("C", 0), Map.entry("C#", 1), Map.entry("Db", 1),
            Map.entry("D", 2), Map.entry("D#", 3), Map.entry("Eb", 3),
            Map.entry("E", 4), Map.entry("F", 5), Map.entry("F#", 6),
            Map.entry("Gb", 6), Map.entry("G", 7), Map.entry("G#", 8),
            Map.entry("Ab", 8), Map.entry("A", 9), Map.entry("A#", 10),
            Map.entry("Bb", 10), Map.entry("B", 11)
        );

        Matcher m = Pattern.compile("(=)?([A-G](?:#|b)?)([+-]?)(\\d*)").matcher(note); // pattern might be wrong (accepts +- without number afterwards)
        if (!m.matches()) throw new IllegalArgumentException("Invalid note: " + note);

        boolean ignoreKey = m.group(1) != null; // '=' represents the ♮ symbol that cancels signature

        String pitchName = m.group(2);
        String baseLetter = pitchName.substring(0, 1);  // e.g. "F" from "F" or "F#"
        int noteOffset = noteOffsets.get(pitchName);    // pitch offset because of the note name
        if (!ignoreKey && !pitchName.contains("#") && !pitchName.contains("b")) { // apply key signature offset
            if (keySharps.contains(baseLetter)) noteOffset += 1;
            else if (keyFlats.contains(baseLetter)) noteOffset -= 1;
        }

        boolean noSign = m.group(3).isEmpty(); // no + or no -
        boolean noNumber = m.group(4).isEmpty();
        int octave = baseOctave + 1; // add 1 because yes


        if (noSign) {
             if (!noNumber) // Absolute octave
                octave = Integer.parseInt(m.group(4));
        }
        else { // relative octave
            octave += Integer.parseInt(m.group(3) + m.group(4));
        }

        return octave * 12 + noteOffset;
    }

    
}
