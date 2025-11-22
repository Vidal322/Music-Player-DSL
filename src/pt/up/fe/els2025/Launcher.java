package pt.up.fe.els2025;

import pt.up.fe.els2025.midi.MidiPlayer;
import static pt.up.fe.els2025.sequences.Sequences.withRepeats;
import static pt.up.fe.els2025.sequences.Sequences.cp2mus8;

public class Launcher {

    public static void main(String[] args) {
        MidiPlayer.play(withRepeats);
        // MidiPlayer.play(cp2mus8);

    }
}
