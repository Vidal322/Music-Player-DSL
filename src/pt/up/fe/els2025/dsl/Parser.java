package pt.up.fe.els2025.dsl;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class Parser {

    private Parser() {}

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
        seqDto.ticksPerQuarterNote = seq.getInt("ticksPerQuarterNote");
        seqDto.bpm = seq.getInt("bpm");
        seqDto.timeSignature = parseTimeSignature(seq.get("timeSignature"));

        JSONArray tracks = seq.getJSONArray("tracks");
        for (int i = 0; i < tracks.length(); i++) {
            JSONObject t = tracks.getJSONObject(i);
            TrackDto track = new TrackDto();
            track.channel = t.getInt("channel");
            track.program = t.getInt("program");

            if (t.has("measures")) {
                track.measures = parseMeasures(t.getJSONArray("measures"));
            }

            seqDto.tracks.add(track);
        }
        return seqDto;
    }

    private static TimeSignature parseTimeSignature(Object ts) {
        if (ts instanceof String s) {
            String[] parts = s.split("/");
            if (parts.length != 2) throw new IllegalArgumentException("Invalid timeSignature: " + s);
            return new TimeSignature(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        } else if (ts instanceof JSONObject obj) {
            return new TimeSignature(obj.getInt("numerator"), obj.getInt("denominator"));
        } else {
            throw new IllegalArgumentException("timeSignature must be \"N/D\" or {numerator,denominator}");
        }
    }

    private static List<EventDto> parseEvents(JSONArray arr) {
        List<EventDto> events = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject e = arr.getJSONObject(i);
            String type = e.getString("type");
            switch (type) {
                case "note" -> {
                    NoteEventDto note = new NoteEventDto();
                    if (e.has("pitch")) note.pitch = e.getInt("pitch");
                    if (e.has("pitches")) {
                        JSONArray ps = e.getJSONArray("pitches");
                        note.pitches = new ArrayList<>();
                        for (int j = 0; j < ps.length(); j++) {
                            note.pitches.add(ps.getInt(j));
                        }
                    }
                    note.velocity = e.optInt("velocity", 100);
                    note.start = e.getDouble("start");
                    note.length = e.getDouble("length");
                    note.tieToNext = e.optBoolean("tieToNext", false);
                    events.add(note);
                }
                case "rest" -> {
                    RestEventDto rest = new RestEventDto();
                    rest.start = e.getDouble("start");
                    rest.length = e.getDouble("length");
                    events.add(rest);
                }
                default -> throw new IllegalArgumentException("Unknown event type: " + type);
            }
        }
        return events;
    }

    private static List<MeasureDto> parseMeasures(JSONArray arr) {
        List<MeasureDto> measures = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject m = arr.getJSONObject(i);
            MeasureDto ms = new MeasureDto();

            if (m.has("repeat")) {
                JSONObject r = m.getJSONObject("repeat");
                RepeatDto rep = new RepeatDto();
                rep.start = r.optBoolean("start", false);
                rep.end = r.optBoolean("end", false);
                rep.times = r.has("times") ? r.getInt("times") : 1;
                ms.repeat = rep;
            }

            if (m.has("events")) {
                ms.events = parseEvents(m.getJSONArray("events"));
            } else {
                ms.events = new ArrayList<>();
            }

            measures.add(ms);
        }
        return measures;
    }
}
