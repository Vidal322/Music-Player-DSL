package pt.up.fe.els2025.midi;

import pt.up.fe.els2025.engine.Expander;
import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.engine.Validator;
import pt.up.fe.els2025.semanticModel.dto.SequenceDto;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import java.util.concurrent.CountDownLatch;

public class MidiPlayer {

    public static void play(SequenceDto seq) {

        FlattenedSequence flatSeq = Expander.expand(seq);
        Validator.Result result = Validator.validate(seq);

        if (!result.ok()) {
            System.out.println("Errors:");
            result.errors().forEach(e -> System.out.println("  - " + e));
        }
        if (result.hasWarn()) {
            System.out.println("Warnings:");
            result.warnings().forEach(w -> System.out.println("  - " + w));
        }


        play(flatSeq);

    }
    public static void play(FlattenedSequence seq) {
        Sequence midiSeq;
        try {
            midiSeq = MidiHandler.handle(seq);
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
            sequencer.setTempoInBPM(seq.bpm);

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
