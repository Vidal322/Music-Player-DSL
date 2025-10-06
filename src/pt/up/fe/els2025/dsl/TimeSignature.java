package pt.up.fe.els2025.dsl;

public class TimeSignature {
    public int numerator;
    public int denominator;
    public boolean dot;

    public  TimeSignature(int numerator, int denominator) {
        this.numerator = numerator;
        this.denominator = denominator;
        this.dot = false;
    }

    public  TimeSignature(int numerator, int denominator, boolean dot) {
        this.numerator = numerator;
        this.denominator = denominator;
        this.dot = dot;
    }
}
