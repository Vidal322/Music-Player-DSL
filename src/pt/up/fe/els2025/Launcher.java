package pt.up.fe.els2025;

import static pt.up.fe.els2025.dsl.fluent.Music.sequence;
import pt.up.fe.els2025.midi.MidiPlayer;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;

public class Launcher {

    public static void main (String[] args) {

        /*Path wish = Path.of("./src/pt/up/fe/els2025/sequences/objective.json");
        SequenceDto seq = Parser.parse(wish);*/

        SequenceDto seqDto = sequence()
                .bpm(96)
                .timeSig(4, 4)
                .key("G")
                .baseOctave(4)

                // ===== Right hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave
                
                // m.1
                .measure()
                .note("F").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(1).add()
                .rest().beats(1).add()
                .note("F").beats(0.25).add()
                .note("F").beats(0.25).add()
                .endMeasure()
                
                // m.2
                .measure()
                .note("G").beats(0.5).add()
                .note("F").beats(0.5).add()
                .note("G").beats(0.5).add()
                .note("B").beats(1).add()
                .note("E").beats(1).add()
                .note("E").beats(0.5).tie().add()
                .endMeasure()

                // m.3
                .measure()
                .note("E").beats(0.5).add()
                .note("F").beats(0.5).add()
                .note("G").beats(0.5).add()
                .note("F").beats(1).add()
                .rest().beats(1.5).add()
                .endMeasure()

                // m.4  (repeat)
                .measure()
                .note("B").beats(0.5).add()
                .note("B").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .endMeasure()

                // m.5
                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .endMeasure()

                // m.6
                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("B").beats(0.25).add()
                .note("C").beats(0.5).add()
                .note("B").beats(0.5).add()
                .endMeasure()

                // m.7 (1)
                .measure()
                .note("B").beats(1).add()
                .note("B").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(0.5).add()
                .note("D").beats(1).add()
                .endMeasure()

                // m.4
                .measure()
                .note("B").beats(0.5).add()
                .note("B").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .endMeasure()

                // m.5
                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .endMeasure()

                // m.6
                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("B").beats(0.25).add()
                .note("C").beats(0.5).add()
                .note("B").beats(0.5).add()
                .endMeasure()

                // m.8 (2)
                .measure()
                .rest().beats(1).add()
                .note("B").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(0.5).add()
                .note("A").beats(1).add()
                .endMeasure()

                // m.9 (repeat)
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
                .endMeasure()

                // m.10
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
                .endMeasure()

                // m.11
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
                .endMeasure()

                // m.12 (1)
                .measure()
                .chord("C", "E").beats(0.5).add()
                .chord("C", "E").beats(0.5).add()
                .chord("C", "E").beats(0.5).add()
                .chord("D", "G").beats(1).add()
                .chord("D","F").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("D").beats(0.5).add()
                .endMeasure()
                // m.9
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
                .endMeasure()

                // m.10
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
                .endMeasure()

                // m.11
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
                .endMeasure()

                //z m.13 (2)
                .measure()
                .chord("G","B").beats(0.5).add()
                .chord("G","B").beats(0.5).add()
                .chord("G","B").beats(0.5).add()
                .chord("B","D+1").beats(1).add()
                .note("Bb").beats(0.5).add()
                .note("A").beats(0.5).add()
                .note("G").beats(0.5).add()
                .endMeasure()

                // m.14
                .measure()
                .note("B").beats(1).add()
                .note("D+1").at(0.125).beats(0.875).add()
                .note("A+1").at(0.25).beats(0.75).add()
                .note("C+1").at(0.375).beats(0.625).add()
                .chord("E","E+1").beats(0.5).add()
                .chord("E","E+1").beats(1).add()
                .chord("D","D+1").beats(0.5).add()
                .note("E").beats(0.33).add()
                .note("G").beats(0.33).add()
                .note("E+1").beats(0.34).add()
                .endMeasure()

                // m.15
                .measure()
                .chord("B", "D+1", "A+1", "C+1").beats(1).add()
                .chord("E","E+1").beats(0.5).add()
                .chord("E","E+1").beats(1).add()
                .chord("F","F+1").beats(1).add()
                .chord("F","F+1").beats(0.25).add()
                .chord("F","F+1").beats(0.25).add()
                .endMeasure()

                .measure()
                .rest().beats(4).add()
                .endMeasure()
                .endTrack()

                // ===== Left hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave
                // m.1
                .measure()
                .chord("D-1", "D-2").beats(1).add()
                .note("D-1").beats(0.5).add()
                .chord("F-1", "A-1").beats(1).add()
                .note("D-1").beats(0.5).add()
                .chord("F-1", "A-1").beats(1).add()
                .endMeasure()

                // m.2
                .measure()
                .chord("C-1", "C-2").beats(1).add()
                .note("C-1").beats(0.5).add()
                .chord("E-1", "F-1").beats(1).add()
                .note("C-1").beats(0.5).add()
                .chord("E-1", "F-1").beats(1).add()
                .endMeasure()

                // m.3
                .measure()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "E-1", "G-1").beats(1.5).add()
                .chord("C-2", "C-3").beats(0.5).add()
                .chord("D-2", "D-3").beats(0.5).add()
                .endMeasure()

                // m.4 (repeat)
                .measure()
                .chord("E-1", "E-2").beats(1.5).add()
                .chord("E-1", "E-2").beats(1.5).add()
                .chord("E-1", "E-2").beats(1).add()
                .endMeasure()

                // m.5
                .measure()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()

                // m.6
                .measure()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1).add()
                .endMeasure()

                // m-7 (1)
                .measure()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()

                // m-4
                .measure()
                .chord("E-1", "E-2").beats(1.5).add()
                .chord("E-1", "E-2").beats(1.5).add()
                .chord("E-1", "E-2").beats(1).add()
                .endMeasure()

                // m-5
                .measure()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()

                // m-6
                .measure()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1).add()
                .endMeasure()

                // m-8 (2)
                .measure()
                .chord("C-1", "C-2").beats(1.5).add()
                .rest().beats(0.5).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-9 (repeat)
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-10
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-11
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-12 (1)
                .measure()
                .chord("C-2", "C-3").beats(0.75).add()
                .chord("C-1", "C-2").beats(0.75).add()
                .chord("D-2", "D-3").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()

                // m-9 (repeat)
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-10
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-11
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-13 (2)
                .measure()
                .chord("C-1", "C-2").beats(0.75).add()
                .chord("C-1", "E-1", "G-1").beats(0.75).add()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "F-1", "A-1").beats(1).add()
                .endMeasure()

                // m-14
                .measure()
                .chord("C-1", "C-2").beats(0.5).add()
                .note("C-1").beats(0.25).add()
                .chord("C-1", "E-1", "G-1").beats(0.75).add()
                .chord("C-1", "C-2").beats(1).add()
                .note("C-1").beats(0.5).add()
                .chord("C-1", "E-1", "G-1").beats(1).add()
                .endMeasure()

                // m-15
                .measure()
                .chord("D-1", "D-2").beats(0.5).add()
                .note("D-1").beats(0.25).add()
                .chord("D-1", "F-1", "A-1").beats(0.75).add()
                .chord("D-1", "D-2").beats(1).add()
                .note("D-1").beats(0.5).add()
                .chord("D-1", "F-1", "A-1").beats(1).add()
                .endMeasure()

                .measure()
                .rest().beats(4).add()
                .endMeasure()

                .endTrack()
                .build();
        // WITH REPEATS
        SequenceDto seq2Dto = sequence()
                .bpm(96)
                .timeSig(4, 4)
                .key("G")
                .baseOctave(4)

                // ===== Right hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave

                // m.1
                .measure()
                .note("F").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(1).add()
                .rest().beats(1).add()
                .note("F").beats(0.25).add()
                .note("F").beats(0.25).add()
                .endMeasure()

                // m.2
                .measure()
                .note("G").beats(0.5).add()
                .note("F").beats(0.5).add()
                .note("G").beats(0.5).add()
                .note("B").beats(1).add()
                .note("E").beats(1).add()
                .note("E").beats(0.5).tie().add()
                .endMeasure()

                // m.3
                .measure()
                .note("E").beats(0.5).add()
                .note("F").beats(0.5).add()
                .note("G").beats(0.5).add()
                .note("F").beats(1).add()
                .rest().beats(1.5).add()
                .endMeasure()

                // m.4  (repeat)
                .measure().repeatStart()
                .note("B").beats(0.5).add()
                .note("B").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .endMeasure()

                // m.5
                .measure()
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("A").beats(0.25).add()
                .note("B").beats(0.5).add()
                .note("A").beats(0.5).add()
                .endMeasure()

                // m.6
                .measure().repeatEnd(2)
                .note("D").beats(0.5).add()
                .note("D").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("B").beats(1).add()
                .note("B").beats(0.25).add()
                .note("B").beats(0.25).add()
                .note("C").beats(0.5).add()
                .note("B").beats(0.5).add()
                .endMeasure()

                // m.7 (1)
                .measure().firstEnding()
                .note("B").beats(1).add()
                .note("B").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(0.5).add()
                .note("D").beats(1).add()
                .endMeasure()

                // m.8 (2)
                .measure().secondEnding()
                .rest().beats(1).add()
                .note("B").beats(0.5).add()
                .note("G").beats(1).add()
                .note("F").beats(0.5).add()
                .note("A").beats(1).add()
                .endMeasure()

                // m.9 (repeat)
                .measure().repeatStart()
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
                .endMeasure()

                // m.10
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
                .endMeasure()

                // m.11
                .measure().repeatEnd(2)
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
                .endMeasure()

                // m.12 (1)
                .measure().firstEnding()
                .chord("C", "E").beats(0.5).add()
                .chord("C", "E").beats(0.5).add()
                .chord("C", "E").beats(0.5).add()
                .chord("D", "G").beats(1).add()
                .chord("D","F").beats(0.5).add()
                .note("E").beats(0.5).add()
                .note("D").beats(0.5).add()
                .endMeasure()

                //z m.13 (2)
                .measure().secondEnding()
                .chord("G","B").beats(0.5).add()
                .chord("G","B").beats(0.5).add()
                .chord("G","B").beats(0.5).add()
                .chord("B","D+1").beats(1).add()
                .note("Bb").beats(0.5).add()
                .note("A").beats(0.5).add()
                .note("G").beats(0.5).add()
                .endMeasure()

                // m.14
                .measure()
                .note("B").beats(1).add()
                .note("D+1").at(0.125).beats(0.875).add()
                .note("A+1").at(0.25).beats(0.75).add()
                .note("C+1").at(0.375).beats(0.625).add()
                .chord("E","E+1").beats(0.5).add()
                .chord("E","E+1").beats(1).add()
                .chord("D","D+1").beats(0.5).add()
                .note("E").beats(0.33).add()
                .note("G").beats(0.33).add()
                .note("E+1").beats(0.34).add()
                .endMeasure()

                // m.15
                .measure()
                .chord("B", "D+1", "A+1", "C+1").beats(1).add()
                .chord("E","E+1").beats(0.5).add()
                .chord("E","E+1").beats(1).add()
                .chord("F","F+1").beats(1).add()
                .chord("F","F+1").beats(0.25).add()
                .chord("F","F+1").beats(0.25).add()
                .endMeasure()

                .measure()
                .rest().beats(4).add()
                .endMeasure()
                .endTrack()

                // ===== Left hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave
                // m.1
                .measure()
                .chord("D-1", "D-2").beats(1).add()
                .note("D-1").beats(0.5).add()
                .chord("F-1", "A-1").beats(1).add()
                .note("D-1").beats(0.5).add()
                .chord("F-1", "A-1").beats(1).add()
                .endMeasure()

                // m.2
                .measure()
                .chord("C-1", "C-2").beats(1).add()
                .note("C-1").beats(0.5).add()
                .chord("E-1", "F-1").beats(1).add()
                .note("C-1").beats(0.5).add()
                .chord("E-1", "F-1").beats(1).add()
                .endMeasure()

                // m.3
                .measure()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "E-1", "G-1").beats(1.5).add()
                .chord("C-2", "C-3").beats(0.5).add()
                .chord("D-2", "D-3").beats(0.5).add()
                .endMeasure()

                // m.4 (repeat)
                .measure().repeatStart()
                .chord("E-1", "E-2").beats(1.5).add()
                .chord("E-1", "E-2").beats(1.5).add()
                .chord("E-1", "E-2").beats(1).add()
                .endMeasure()

                // m.5
                .measure()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()

                // m.6
                .measure().repeatEnd(2)
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1).add()
                .endMeasure()

                // m-7 (1)
                .measure().firstEnding()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("C-1", "C-2").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()

                // m-8 (2)
                .measure().secondEnding()
                .chord("C-1", "C-2").beats(1.5).add()
                .rest().beats(0.5).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-9 (repeat)
                .measure().repeatStart()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-10
                .measure()
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-11
                .measure().repeatEnd(2)
                .chord("E-1", "E-2").beats(2).add()
                .rest().beats(2).add()
                .endMeasure()

                // m-12 (1)
                .measure().firstEnding()
                .chord("C-2", "C-3").beats(0.75).add()
                .chord("C-1", "C-2").beats(0.75).add()
                .chord("D-2", "D-3").beats(1.5).add()
                .chord("D-1", "D-2").beats(1).add()
                .endMeasure()


                // m-13 (2)
                .measure().secondEnding()
                .chord("C-1", "C-2").beats(0.75).add()
                .chord("C-1", "E-1", "G-1").beats(0.75).add()
                .chord("D-1", "D-2").beats(1.5).add()
                .chord("D-1", "F-1", "A-1").beats(1).add()
                .endMeasure()

                // m-14
                .measure()
                .chord("C-1", "C-2").beats(0.5).add()
                .note("C-1").beats(0.25).add()
                .chord("C-1", "E-1", "G-1").beats(0.75).add()
                .chord("C-1", "C-2").beats(1).add()
                .note("C-1").beats(0.5).add()
                .chord("C-1", "E-1", "G-1").beats(1).add()
                .endMeasure()

                // m-15
                .measure()
                .chord("D-1", "D-2").beats(0.5).add()
                .note("D-1").beats(0.25).add()
                .chord("D-1", "F-1", "A-1").beats(0.75).add()
                .chord("D-1", "D-2").beats(1).add()
                .note("D-1").beats(0.5).add()
                .chord("D-1", "F-1", "A-1").beats(1).add()
                .endMeasure()

                .measure()
                .rest().beats(4).add()
                .endMeasure()

                .endTrack()
                .build();

                

        MidiPlayer.play(seq2Dto);



    }

}
