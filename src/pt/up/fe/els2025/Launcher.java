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

        SequenceDto seqDto = sequence()
                .bpm(96)
                .timeSig(4, 4)
                .key("G")          // one sharp in the image → G major
                .baseOctave(4)

                // ===== Right hand  =====
                .track("Piano").defaultVelocity(80).baseOctave(4) // melody sits around 5th octave
                // m.1
                .measure()
                .note("F").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(1).add()
                .rest().beats(1).add()
                .note("F").beats(0.25).add()
                .note("F").beats(0.25).add()
                // m.2
                .measure()
                .note("G").beats(0.5).add()
                .note("F").beats(0.5).add()
                .note("G").beats(0.5).add()
                .note("B").beats(1).add()
                .note("E").beats(1).add()
                .note("E").beats(0.5).add()// has to tie to next
                // m.3
                .measure()
                .note("E").beats(0.5).add()
                .note("F").beats(0.5).add()
                .note("G").beats(0.5).add()
                .note("F").beats(1).add()
                .rest().beats(1.5).add()
                // m.4  (repeat)
                .measure()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("A").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()

                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()

                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("B").beats(0.25).add()
                .note("C").beats(0.5).add()
                .note("B").beats(0.5).add()
                //1
                .measure()
                .note("B").beats(1).add()
                .note("B").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(0.5).add()
                .note("D").beats(1).add()

                .measure()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("A").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()

                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()

                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("B").beats(0.25).add()
                .note("C").beats(0.5).add()
                .note("B").beats(0.5).add()
                // 2
                .measure()
                .rest().beats(1).add()
                .note("B").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(0.5).add()
                .note("A").beats(1).add()
                // linnha 3
                .measure()
                .rest().beats(0.5).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("G").beats(0.5).add()
                .note("E").beats(0.5).add()

                .measure()
                .rest().beats(0.5).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()

.measure()
                .rest().beats(0.5).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("G").beats(0.5).add()
                .note("E").beats(0.5).add()
                //linha 4
                .chord("E","C").beats(0.5).add()
                .chord("E","C").beats(0.5).add()
                .chord("E","C").beats(0.5).add()
                .chord("D", "G").beats(1).add()
                .chord("D","F").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("D").beats(0.5).add()

                                .measure()
                .rest().beats(0.5).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("G").beats(0.5).add()
                .note("E").beats(0.5).add()

                .measure()
                .rest().beats(0.5).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()

.measure()
                .rest().beats(0.5).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("E").beats(0.25).add()
                .note("G").beats(0.5).add()
                .note("E").beats(0.5).add()

                .measure()
                .chord("G","B").beats(0.5).add()
                .chord("G","B").beats(0.5).add()
                .chord("G","B").beats(0.5).add()
                .chord("B","D").beats(1).add()
                .note("Bb").beats(0.5).add()
                .note("A").beats(0.5).add()
                .note("G").beats(0.5).add()

                .measure()
                .note("B").beats(1).add()
                .note("D").at(0.125).beats(0.875).add()
                .note("G+1").at(0.25).beats(0.75).add()
                .note("B+1").at(0.375).beats(0.625).add()
                .chord("E","E+1").beats(0.5).add()
                .chord("E","E+1").beats(1).add()
                .chord("D", "D+1" ).beats(0.5).add()
                .note("E").beats(0.33).add()
                .note("G").beats(0.33).add()
                .note("E+1").beats(0.33).add()

                .measure()
                .note("B").beats(1).add()
                .note("D").at(0.125).beats(0.875).add()
                .note("G+1").at(0.25).beats(0.75).add()
                .note("B+1").at(0.375).beats(0.625).add()
                .chord("E","E+1").beats(0.5).add()
                .chord("E","E+1").beats(1).add()
                .chord("F", "F+1").beats(1).add()
                .chord("F","F+1").beats(0.25).add()
                .chord("F","F+1").beats(0.25).add()

                .endTrack()

                                .build();




        MidiPlayer.play(seqDto);



    }

}
