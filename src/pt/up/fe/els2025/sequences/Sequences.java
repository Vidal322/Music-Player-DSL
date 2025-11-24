package pt.up.fe.els2025.sequences;

import static pt.up.fe.els2025.dsl.fluent.Music.sequence;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;

public class Sequences {

    public static SequenceDto withRepeats = buildWithRepeats();
    public static SequenceDto cp2mus8 = buildCp2mus8();

    private static SequenceDto buildWithRepeats() {
        return sequence()
                .bpm(96)
                .timeSig(4, 4)
                .key("G")
                .baseOctave(4)
                // ===== Right hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave

                // m.1
                .measure()
                .note("F").beats(0.5)
                .note("G").beats(1)
                .note("F").beats(1)
                .rest().beats(1)
                .note("F").beats(0.25)
                .note("F").beats(0.25)
                
                // m.2
                .measure()
                .note("G").beats(0.5)
                .note("F").beats(0.5)
                .note("G").beats(0.5)
                .note("B").beats(1)
                .note("E").beats(1)
                .note("E").beats(0.5).tie()
                
                // m.3
                .measure()
                .note("E").beats(0.5)
                .note("F").beats(0.5)
                .note("G").beats(0.5)
                .note("F").beats(1)
                .rest().beats(1.5)
                
                // m.4  (repeat)
                .measure().repeatStart()
                .note("B").beats(0.5)
                .note("B").beats(0.5)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("A").beats(0.5)
                
                // m.5
                .measure()
                .note("D").beats(0.5)
                .note("D").beats(0.5)
                .note("E").beats(0.5)
                .note("B").beats(1)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("A").beats(0.5)
                
                // m.6
                .measure().repeatEnd(2)
                .note("D").beats(0.5)
                .note("D").beats(0.5)
                .note("E").beats(0.5)
                .note("B").beats(1)
                .note("B").beats(0.25)
                .note("B").beats(0.25)
                .note("C").beats(0.5)
                .note("B").beats(0.5)
                
                // m.7 (1)
                .measure().firstEnding()
                .note("B").beats(1)
                .note("B").beats(0.5)
                .note("G").beats(1)
                .note("F").beats(0.5)
                .note("D").beats(1)
                
                // m.8 (2)
                .measure().secondEnding()
                .rest().beats(1)
                .note("B").beats(0.5)
                .note("G").beats(1)
                .note("F").beats(0.5)
                .note("A").beats(1)
                
                // m.9 (repeat)
                .measure().repeatStart()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("G").beats(0.5).staccato()
                .note("E").beats(0.5).staccato()
                
                // m.10
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("B").beats(0.5).staccato()
                .note("A").beats(0.5).staccato()
                
                // m.11
                .measure().repeatEnd(2)
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("G").beats(0.5).staccato()
                .note("E").beats(0.5).staccato()
                
                // m.12 (1)
                .measure().firstEnding()
                .chord("C", "E").beats(0.5)
                .chord("C", "E").beats(0.5)
                .chord("C", "E").beats(0.5)
                .chord("D", "G").beats(1)
                .chord("D", "F").beats(0.5)
                .note("E").beats(0.5)
                .note("D").beats(0.5)
                
                //z m.13 (2)
                .measure().secondEnding()
                .chord("G", "B").beats(0.5)
                .chord("G", "B").beats(0.5)
                .chord("G", "B").beats(0.5)
                .chord("B", "D+1").beats(1)
                .note("Bb").beats(0.5)
                .note("A").beats(0.5)
                .note("G").beats(0.5)
                
                // m.14
                .measure()
                .arpeggio("B", "D+1", "A+1", "C+1")
                .chord("E", "E+1").beats(0.5)
                .chord("E", "E+1").beats(1)
                .chord("D", "D+1").beats(0.5)
                .triplet("E", "G", "E+1").beats(0.5)
                
                // m.15
                .measure()
                .chord("B", "D+1", "A+1", "C+1").beats(1)
                .chord("E", "E+1").beats(0.5)
                .chord("E", "E+1").beats(1)
                .chord("F", "F+1").beats(1)
                .chord("F", "F+1").beats(0.25)
                .chord("F", "F+1").beats(0.25)
                
                .measure()
                .rest().beats(4)
                
                // ===== Left hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave
                // m.1
                .measure()
                .chord("D-1", "D-2").beats(1)
                .note("D-1").beats(0.5)
                .chord("F-1", "A-1").beats(1)
                .note("D-1").beats(0.5)
                .chord("F-1", "A-1").beats(1)
                
                // m.2
                .measure()
                .chord("C-1", "C-2").beats(1)
                .note("C-1").beats(0.5)
                .chord("E-1", "F-1").beats(1)
                .note("C-1").beats(0.5)
                .chord("E-1", "F-1").beats(1)
                
                // m.3
                .measure()
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "E-1", "G-1").beats(1.5)
                .chord("C-2", "C-3").beats(0.5)
                .chord("D-2", "D-3").beats(0.5)
                
                // m.4 (repeat)
                .measure().repeatStart()
                .chord("E-1", "E-2").beats(1.5)
                .chord("E-1", "E-2").beats(1.5)
                .chord("E-1", "E-2").beats(1)
                
                // m.5
                .measure()
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m.6
                .measure().repeatEnd(2)
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1)
                
                // m-7 (1)
                .measure().firstEnding()
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m-8 (2)
                .measure().secondEnding()
                .chord("C-1", "C-2").beats(1.5)
                .rest().beats(0.5)
                .rest().beats(2)
                
                // m-9 (repeat)
                .measure().repeatStart()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-10
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-11
                .measure().repeatEnd(2)
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-12 (1)
                .measure().firstEnding()
                .chord("C-2", "C-3").beats(0.75)
                .chord("C-1", "C-2").beats(0.75)
                .chord("D-2", "D-3").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m-13 (2)
                .measure().secondEnding()
                .chord("C-1", "C-2").beats(0.75)
                .chord("C-1", "E-1", "G-1").beats(0.75)
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "F-1", "A-1").beats(1)
                
                // m-14
                .measure()
                .chord("C-1", "C-2").beats(0.5)
                .note("C-1").beats(0.25)
                .chord("C-1", "E-1", "G-1").beats(0.75)
                .chord("C-1", "C-2").beats(1)
                .note("C-1").beats(0.5)
                .chord("C-1", "E-1", "G-1").beats(1)
                
                // m-15
                .measure()
                .chord("D-1", "D-2").beats(0.5)
                .note("D-1").beats(0.25)
                .chord("D-1", "F-1", "A-1").beats(0.75)
                .chord("D-1", "D-2").beats(1)
                .note("D-1").beats(0.5)
                .chord("D-1", "F-1", "A-1").beats(1)
                
                .measure()
                .rest().beats(4)
                
                .buildSequence();

    }

    private static SequenceDto buildCp2mus8() {
        return sequence()
                .bpm(96)
                .timeSig(4, 4)
                .key("G")
                .baseOctave(4)
                // ===== Right hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave

                // m.1
                .measure()
                .note("F").beats(0.5)
                .note("G").beats(1)
                .note("F").beats(1)
                .rest().beats(1).add()
                .note("F").beats(0.25)
                .note("F").beats(0.25)
                // m.2
                .measure()
                .note("G").beats(0.5)
                .note("F").beats(0.5)
                .note("G").beats(0.5)
                .note("B").beats(1)
                .note("E").beats(1)
                .note("E").beats(0.5).tie()
                
                // m.3
                .measure()
                .note("E").beats(0.5)
                .note("F").beats(0.5)
                .note("G").beats(0.5)
                .note("F").beats(1)
                .rest().beats(1.5)
                
                // m.4  (repeat)
                .measure()
                .note("B").beats(0.5)
                .note("B").beats(0.5)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("A").beats(0.5)
                
                // m.5
                .measure()
                .note("D").beats(0.5)
                .note("D").beats(0.5)
                .note("E").beats(0.5)
                .note("B").beats(1)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("A").beats(0.5)
                
                // m.6
                .measure()
                .note("D").beats(0.5)
                .note("D").beats(0.5)
                .note("E").beats(0.5)
                .note("B").beats(1)
                .note("B").beats(0.25)
                .note("B").beats(0.25)
                .note("C").beats(0.5)
                .note("B").beats(0.5)
                
                // m.7 (1)
                .measure()
                .note("B").beats(1)
                .note("B").beats(0.5)
                .note("G").beats(1)
                .note("F").beats(0.5)
                .note("D").beats(1)
                
                // m.4
                .measure()
                .note("B").beats(0.5)
                .note("B").beats(0.5)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("A").beats(0.5)
                
                // m.5
                .measure()
                .note("D").beats(0.5)
                .note("D").beats(0.5)
                .note("E").beats(0.5)
                .note("B").beats(1)
                .note("B").beats(0.25)
                .note("A").beats(0.25)
                .note("B").beats(0.5)
                .note("A").beats(0.5)
                
                // m.6
                .measure()
                .note("D").beats(0.5)
                .note("D").beats(0.5)
                .note("E").beats(0.5)
                .note("B").beats(1)
                .note("B").beats(0.25)
                .note("B").beats(0.25)
                .note("C").beats(0.5)
                .note("B").beats(0.5)
                
                // m.8 (2)
                .measure()
                .rest().beats(1)
                .note("B").beats(0.5)
                .note("G").beats(1)
                .note("F").beats(0.5)
                .note("A").beats(1)
                
                // m.9 (repeat)
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("G").beats(0.5).staccato()
                .note("E").beats(0.5).staccato()
                
                // m.10
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("B").beats(0.5).staccato()
                .note("A").beats(0.5).staccato()
                
                // m.11
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("G").beats(0.5).staccato()
                .note("E").beats(0.5).staccato()
                
                // m.12 (1)
                .measure()
                .chord("C", "E").beats(0.5)
                .chord("C", "E").beats(0.5)
                .chord("C", "E").beats(0.5)
                .chord("D", "G").beats(1)
                .chord("D", "F").beats(0.5)
                .note("E").beats(0.5)
                .note("D").beats(0.5)
                
                // m.9
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("G").beats(0.5).staccato()
                .note("E").beats(0.5).staccato()
                
                // m.10
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("B").beats(0.5).staccato()
                .note("A").beats(0.5).staccato()
                
                // m.11
                .measure()
                .rest().beats(0.5)
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("E").beats(0.25).staccato()
                .note("G").beats(0.5).staccato()
                .note("E").beats(0.5).staccato()
                
                //z m.13 (2)
                .measure()
                .chord("G", "B").beats(0.5)
                .chord("G", "B").beats(0.5)
                .chord("G", "B").beats(0.5)
                .chord("B", "D+1").beats(1)
                .note("Bb").beats(0.5)
                .note("A").beats(0.5)
                .note("G").beats(0.5)
                
                // m.14
                .measure()
                .arpeggio("B", "D+1", "A+1", "C+1")
                .chord("E", "E+1").beats(0.5)
                .chord("E", "E+1").beats(1)
                .chord("D", "D+1").beats(0.5)
                .triplet("E", "G", "E+1").beats(0.5)
                
                // m.15
                .measure()
                .chord("B", "D+1", "A+1", "C+1").beats(1)
                .chord("E", "E+1").beats(0.5)
                .chord("E", "E+1").beats(1)
                .chord("F", "F+1").beats(1)
                .chord("F", "F+1").beats(0.25)
                .chord("F", "F+1").beats(0.25)
                
                .measure()
                .rest().beats(4)
                
                
                // ===== Left hand  =====
                .track("Piano").velocity(80).baseOctave(4) // melody sits around 5th octave
                // m.1
                .measure()
                .chord("D-1", "D-2").beats(1)
                .note("D-1").beats(0.5)
                .chord("F-1", "A-1").beats(1)
                .note("D-1").beats(0.5)
                .chord("F-1", "A-1").beats(1)
                
                // m.2
                .measure()
                .chord("C-1", "C-2").beats(1)
                .note("C-1").beats(0.5)
                .chord("E-1", "F-1").beats(1)
                .note("C-1").beats(0.5)
                .chord("E-1", "F-1").beats(1)
                
                // m.3
                .measure()
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "E-1", "G-1").beats(1.5)
                .chord("C-2", "C-3").beats(0.5)
                .chord("D-2", "D-3").beats(0.5)
                
                // m.4 (repeat)
                .measure()
                .chord("E-1", "E-2").beats(1.5)
                .chord("E-1", "E-2").beats(1.5)
                .chord("E-1", "E-2").beats(1)
                
                // m.5
                .measure()
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m.6
                .measure()
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1)
                
                // m-7 (1)
                .measure()
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m-4
                .measure()
                .chord("E-1", "E-2").beats(1.5)
                .chord("E-1", "E-2").beats(1.5)
                .chord("E-1", "E-2").beats(1)
                
                // m-5
                .measure()
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m-6
                .measure()
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1.5)
                .chord("C-1", "C-2").beats(1)
                
                // m-8 (2)
                .measure()
                .chord("C-1", "C-2").beats(1.5)
                .rest().beats(0.5)
                .rest().beats(2)
                
                // m-9 (repeat)
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-10
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-11
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-12 (1)
                .measure()
                .chord("C-2", "C-3").beats(0.75)
                .chord("C-1", "C-2").beats(0.75)
                .chord("D-2", "D-3").beats(1.5)
                .chord("D-1", "D-2").beats(1)
                
                // m-9 (repeat)
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-10
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-11
                .measure()
                .chord("E-1", "E-2").beats(2)
                .rest().beats(2)
                
                // m-13 (2)
                .measure()
                .chord("C-1", "C-2").beats(0.75)
                .chord("C-1", "E-1", "G-1").beats(0.75)
                .chord("D-1", "D-2").beats(1.5)
                .chord("D-1", "F-1", "A-1").beats(1)
                
                // m-14
                .measure()
                .chord("C-1", "C-2").beats(0.5)
                .note("C-1").beats(0.25)
                .chord("C-1", "E-1", "G-1").beats(0.75)
                .chord("C-1", "C-2").beats(1)
                .note("C-1").beats(0.5)
                .chord("C-1", "E-1", "G-1").beats(1)
                
                // m-15
                .measure()
                .chord("D-1", "D-2").beats(0.5)
                .note("D-1").beats(0.25)
                .chord("D-1", "F-1", "A-1").beats(0.75)
                .chord("D-1", "D-2").beats(1)
                .note("D-1").beats(0.5)
                .chord("D-1", "F-1", "A-1").beats(1)
                
                .measure()
                .rest().beats(4)
                
                
                .buildSequence();
    }

}
