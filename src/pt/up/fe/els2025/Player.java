package pt.up.fe.els2025;

import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;

import pt.up.fe.els2025.dsl.Parser;
import pt.up.fe.els2025.dsl.SequenceDto;
import pt.up.fe.els2025.engine.Expander;
import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.midi.MidiHandler;

public class Player {

    public static void main (String[] args) {

        Path wish = Path.of("./src/pt/up/fe/els2025/sequences/new-format-example.json");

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
            sequencer.setTempoInBPM(seqWish.bpm);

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
