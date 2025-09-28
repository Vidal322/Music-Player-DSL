package pt.up.fe.els2025.engine;

import pt.up.fe.els2025.dsl.SequenceDto;

import javax.sound.midi.Sequence;

public class Expander {
    public FlattenedSequence expand(SequenceDto sequenceDto) {
        FlattenedSequence flattenedSequence = new FlattenedSequence();

        //TODO: CP1 -> define tickOn and tickOffs and handle tieToNext
        //TOOD: CP2 -> expand repeats

        return flattenedSequence;
    }
}
