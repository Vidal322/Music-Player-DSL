package pt.up.fe.els2025;

import javax.sound.midi.*;
import java.util.concurrent.CountDownLatch;

public class PlayMidi {

    public static void main(String[] args) {

        int[] notes = {60, 62, 64, 65, 67, 69, 71, 72};
        double[] duration = {1, 1, 1, 1f / 2, 1f / 2, 1, 1, 1};

        var player = new PlayMidi();
        player.playMidi(notes, duration);
    }


    public void playMidi(int[] notes, double[] duration) {

        try {

            // A static method of MidiSystem that returns a sequencer instance.
            Sequencer sequencer = MidiSystem.getSequencer();

            sequencer.open();
            System.out.println("Sequencer is open.");

            // Tempo
            int bpm = 120;

            // Allows up to 1/16 of a quarter note
            int ticksPerQuarterNote = 16;


            // Creating a sequence
            // PPQ(Pulse per ticks) is used to specify timing type
            Sequence sequence = new Sequence(Sequence.PPQ, ticksPerQuarterNote);

            // To later await on the sequence
            CountDownLatch done = new CountDownLatch(1);

            // When we arrive at the end of the track, drop countdown
            sequencer.addMetaEventListener(meta -> {
                if (meta.getType() == 0x2F) { // End of Track
                    done.countDown();
                }
            });


            long currentTick = 0;

            // Add some silence at the beginning
            currentTick += ticksPerQuarterNote * 8;


            // Creating a track on our sequence upon which
            // MIDI events would be placed
            Track track = sequence.createTrack();
            /*
            // Adding some events to the track
            for (int i = 0; i < notes.length; i++) {

                // Add Note On event
                track.add(new MidiEvent(noteOn(1, notes[i], 100), currentTick));

                currentTick += (int) (ticksPerQuarterNote * duration[i]);

                // Add Note Off event
                track.add(new MidiEvent(noteOff(1, notes[i], 100), currentTick));
            }
*/
            // Add silence at the end of the track,
            track.add(new MidiEvent(noteOn(1, 60, 0), currentTick));
            track.add(new MidiEvent(noteOff(1, 60, 0), currentTick + ticksPerQuarterNote * 4));
            Track track1 = sequence.createTrack();

            // Adding some events to the track
            for (int i = 0; i < notes.length; i++) {

                // Add Note On event
                track.add(new MidiEvent(noteOn(1, notes[i], 100), currentTick));
                track1.add(new MidiEvent(noteOn(1, notes[i] + 4, 100), currentTick));
                track1.add(new MidiEvent(noteOn(1, notes[i] + 8, 100), currentTick));

                currentTick += (int) (ticksPerQuarterNote * duration[i]);

                // Add Note Off event
                track.add(new MidiEvent(noteOff(1, notes[i], 100), currentTick));
                track1.add(new MidiEvent(noteOff(1, notes[i] + 4, 100), currentTick));
                track1.add(new MidiEvent(noteOff(1, notes[i] + 8, 100), currentTick));
            }

            // Add silence at the end of the track,
            track.add(new MidiEvent(noteOn(1, 60, 0), currentTick));
            track.add(new MidiEvent(noteOff(1, 60, 0), currentTick + ticksPerQuarterNote * 4));



            // Setting our sequence so that the sequencer can run it on synthesizer
            sequencer.setSequence(sequence);

            // Specifies the beat rate in beats per minute.
            sequencer.setTempoInBPM(bpm);

            // Sequencer starts to play notes
            sequencer.start();

            // Away until end of the track is reached
            done.await();

            // Sequence finished, close
            sequencer.close();
            System.out.println("Sequencer is closed.");

        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }


    }

    public ShortMessage noteOn(int channel, int note, int volume) {
        try {
            ShortMessage message = new ShortMessage();
            message.setMessage(ShortMessage.NOTE_ON, channel, note, volume);
            return message;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public ShortMessage noteOff(int channel, int note, int volume) {
        try {
            ShortMessage message = new ShortMessage();
            message.setMessage(ShortMessage.NOTE_OFF, channel, note, volume);
            return message;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }


}