package pt.up.fe.els2025;

import pt.up.fe.els2025.dsl.Parser;
import pt.up.fe.els2025.dsl.SequenceDto;

import java.nio.file.Path;

public class Player {

    public static void main (String[] args) {

        String path1 = "/home/pedrovidal/00_universidade/mestrado/25_26_Ano2/ELS/els2025-8/src/pt/up/fe/els2025/sequences/cp1_example.json";
        Path sequence1Path = Path.of(path1);

        SequenceDto seq1 = Parser.parse(sequence1Path);

        System.out.println("hello");

    }

}
