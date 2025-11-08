package pt.up.fe.els2025;

import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;

import pt.up.fe.els2025.midi.MidiPlayer;
import pt.up.fe.els2025.semanticModel.Parser;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;
import pt.up.fe.els2025.engine.Expander;
import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.midi.MidiHandler;

public class Launcher {

    public static void main (String[] args) {

        Path wish = Path.of("./src/pt/up/fe/els2025/sequences/objective.json");
        SequenceDto seq = Parser.parse(wish);

        MidiPlayer.play(seq);


    }

}
