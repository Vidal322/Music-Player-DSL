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

        FlattenedSequence fs = sequence()
                .bpm(100).timeSig(4,4)
                .key("G").baseOctave(4)                 // sequence defaults

                .track(0).program(0)                    // piano
                .note("C4").beats(1).velocity(90).add()
                .chord("C4","E4","G4").beats(2).add()
                .rest().beats(1).add()
                .endTrack()

                .track(9).key("C").baseOctave(2)       // drums: override context if you want
                .note("C").beats(0.5).add()
                .note(36).at(0).beats(1).add()
                .note(38).at(2).beats(1).add()
                .endTrack()

                .build();

        MidiPlayer.play(fs);



    }

}
