package pt.up.fe.els2025.semanticModel.dto;

import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class KeySignatureMap {
    public static final Map<String, Set<String>> KEY_SHARPS = Map.of(
            "C", Set.of(),
            "G", Set.of("F"),
            "D", Set.of("F", "C"),
            "A", Set.of("F", "C", "G"),
            "E", Set.of("F", "C", "G", "D"),
            "B", Set.of("F", "C", "G", "D", "A"),
            "F#", Set.of("F", "C", "G", "D", "A", "E"),
            "C#", Set.of("F", "C", "G", "D", "A", "E", "B")
    );

    public static final Map<String, Set<String>> KEY_FLATS = Map.of(
            "C", Set.of(),
            "F", Set.of("B"),
            "Bb", Set.of("B", "E"),
            "Eb", Set.of("B", "E", "A"),
            "Ab", Set.of("B", "E", "A", "D"),
            "Db", Set.of("B", "E", "A", "D", "G"),
            "Gb", Set.of("B", "E", "A", "D", "G", "C"),
            "Cb", Set.of("B", "E", "A", "D", "G", "C", "F")
    );

    public static String validKeyList() {
        return String.join(", ",
                Stream.concat(
                        KeySignatureMap.KEY_SHARPS.keySet().stream(),
                        KeySignatureMap.KEY_FLATS.keySet().stream()
                ).distinct().sorted().toList()
        );
    }
}
