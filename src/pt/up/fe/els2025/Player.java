package pt.up.fe.els2025;

import pt.up.fe.els2025.dsl.Parser;
import pt.up.fe.els2025.dsl.SequenceDto;
import pt.up.fe.els2025.engine.Expander;
import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.midi.MidiHandler;

import javax.sound.midi.*;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

public class Player {

    public static void main (String[] args) {

        String path1 = "/home/pedrovidal/00_universidade/mestrado/25_26_Ano2/ELS/els2025-8/src/pt/up/fe/els2025/sequences/cp1_example.json";
        Path sequence1Path = Path.of(path1);

        Path wish = Path.of("/home/pedrovidal/00_universidade/mestrado/25_26_Ano2/ELS/els2025-8/src/pt/up/fe/els2025/sequences/wish_you_were_here.json");

        SequenceDto seq1 = Parser.parse(sequence1Path);

        SequenceDto seqWish = Parser.parse(wish);

        FlattenedSequence flatSeq = Expander.expand(seqWish);

        Sequence midiSeq;
        try {
            midiSeq = MidiHandler.handle(flatSeq);
        } catch (InvalidMidiDataException e) {
            throw new RuntimeException(e) ;
        }

        try {
            Sequencer sequencer = MidiSystem.getSequencer();

            sequencer.open();
            System.out.println("Sequencer is open.");

            // To later await on the sequence
            CountDownLatch done = new CountDownLatch(1);

            // When we arrive at the end of the track, drop countdown
            sequencer.addMetaEventListener(meta -> {
                if (meta.getType() == 0x2F) { // End of Track
                    done.countDown();
                }
            });

            sequencer.setSequence(midiSeq);

            // Specifies the beat rate in beats per minute.
            sequencer.setTempoInBPM(seq1.bpm);

            // Sequencer starts to play notes
            sequencer.start();

            // Away until end of the track is reached
            done.await();

            // Sequence finished, close
            sequencer.close();
            System.out.println("Sequencer is closed.");
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }


    }

}
