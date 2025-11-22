package pt.up.fe.els2025.midi;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import pt.up.fe.els2025.engine.FlattenedNote;
import pt.up.fe.els2025.engine.FlattenedSequence;
import pt.up.fe.els2025.engine.FlattenedTrack;

public class MidiHandler {

    public static Sequence handle(FlattenedSequence sequence) throws InvalidMidiDataException {
        Sequence resultSequence = new Sequence(Sequence.PPQ, sequence.ticksPerQuarterNote);

        for (FlattenedTrack t : sequence.tracks) {
            Track midiTrack = resultSequence.createTrack();

            if (t.program >= 0 && t.program <= 127) {
                midiTrack.add(new MidiEvent(programChange(t.channel, t.program), 0));
            }

            for (FlattenedNote n : t.notes) {
                midiTrack.add(new MidiEvent(noteOn(t.channel, n.pitch, n.velocity), n.onTick));

                midiTrack.add(new MidiEvent(noteOff(t.channel, n.pitch, n.velocity), n.offTick));
            }
        }

        return resultSequence;
    }

    public static ShortMessage noteOn(int channel, int note, int volume) {
        try {
            ShortMessage message = new ShortMessage();
            message.setMessage(ShortMessage.NOTE_ON, channel, note, volume);
            return message;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static ShortMessage noteOff(int channel, int note, int volume) {
        try {
            ShortMessage message = new ShortMessage();
            message.setMessage(ShortMessage.NOTE_OFF, channel, note, volume);
            return message;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static ShortMessage programChange(int channel, int program) {
        try {
            ShortMessage message = new ShortMessage();
            message.setMessage(ShortMessage.PROGRAM_CHANGE, channel, program, 0);
            return message;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
