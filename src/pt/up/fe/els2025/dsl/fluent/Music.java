package pt.up.fe.els2025.dsl.fluent;

public final class Music {
    private Music() {}

    public static SequenceBuilder sequence() {
        return new SequenceBuilder();
    }
}
