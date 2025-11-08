package pt.up.fe.els2025;

import java.nio.file.Path;


import pt.up.fe.els2025.midi.MidiPlayer;
import pt.up.fe.els2025.semanticModel.Parser;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;

import pt.up.fe.els2025.engine.FlattenedSequence;

import static pt.up.fe.els2025.dsl.fluent.Music.sequence;

public class Launcher {

    public static void main (String[] args) {

        Path wish = Path.of("./src/pt/up/fe/els2025/sequences/objective.json");
        SequenceDto seq = Parser.parse(wish);

                MidiPlayer.play(seq);


    }

}
