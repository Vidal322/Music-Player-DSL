package pt.up.fe.els2025;

import java.nio.file.Path;


import pt.up.fe.els2025.dsl.fluent.SequenceBuilder;
import pt.up.fe.els2025.midi.MidiPlayer;
import pt.up.fe.els2025.semanticModel.Parser;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;

import pt.up.fe.els2025.engine.FlattenedSequence;

import static pt.up.fe.els2025.dsl.fluent.Music.sequence;

public class Launcher {

    public static void main (String[] args) {

        Path wish = Path.of("./src/pt/up/fe/els2025/sequences/objective.json");
        SequenceDto seq = Parser.parse(wish);

        SequenceDto seqDto = new SequenceBuilder()
                .bpm(100)
                .timeSig(4, 4)
                .key("C")
                .baseOctave(4)

                // Piano track
                .track("Piano")
                .defaultVelocity(90)
                .measure()
                .note("C4").beats(1).add()
                .note("E4").beats(1).add()
                .note("G4").beats(2).add()
                .measure()
                .chord("C4", "E4", "G4").beats(2).add()
                .rest().beats(1).add()
                .note("F4").beats(1).add()
                .endTrack()

                // Drum track (percussion channel)
                .track("Drums")
                .defaultVelocity(100)
                .measure()
                .note(35).beats(1).add()   //
                .note(38).beats(1).add()   // Snare
                .note(42).beats(1).add()   // Closed Hi-hat
                .rest().beats(1).add()
                .endTrack()

                .build();
        MidiPlayer.play(seqDto);



    }

}
