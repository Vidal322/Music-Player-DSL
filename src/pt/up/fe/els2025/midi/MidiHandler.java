package pt.up.fe.els2025.midi;

import pt.up.fe.els2025.engine.FlattenedSequence;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.Sequence;

public class MidiHandler {

    public Sequence handle(FlattenedSequence sequence) throws InvalidMidiDataException {
        Sequence resultSequence = new Sequence(Sequence.PPQ, sequence.ticksPerQuarterNote);

        return resultSequence;
    }

}
