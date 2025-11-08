package pt.up.fe.els2025.semanticModel.dto;

import java.util.HashMap;
import java.util.Map;

public class InstrumentMap {
    public static class InstrumentInfo {
        public int channel;
        public int program;
        public InstrumentInfo(int channel, int program) {
            this.channel = channel;
            this.program = program;
        }
    }

    public static final Map<String, InstrumentInfo> INSTRUMENTS = new HashMap<>();

    static {
        INSTRUMENTS.put("Piano", new InstrumentInfo(1, 25));      // Acoustic Grand Piano
        // TODO check if others work
        INSTRUMENTS.put("Electric Piano", new InstrumentInfo(0, 4));
        INSTRUMENTS.put("Guitar", new InstrumentInfo(1, 24));    // Acoustic Guitar (nylon)
        INSTRUMENTS.put("Distorted Guitar", new InstrumentInfo(1, 30));
        INSTRUMENTS.put("Bass", new InstrumentInfo(2, 32));      // Acoustic Bass
        INSTRUMENTS.put("Strings", new InstrumentInfo(3, 48));   // String Ensemble
        INSTRUMENTS.put("Flute", new InstrumentInfo(5, 73));
        INSTRUMENTS.put("Trumpet", new InstrumentInfo(4, 56));
        INSTRUMENTS.put("Synth", new InstrumentInfo(6, 80));     // Synth Lead
        INSTRUMENTS.put("Drums", new InstrumentInfo(9, -1));     // Channel 9 = percussion
    }
}

