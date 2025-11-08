package pt.up.fe.els2025.semanticModel.dto;

public class TimeSignatureDto {
    public int numerator;
    public int denominator;
    public boolean dot;

    public TimeSignatureDto(int numerator, int denominator) {
        this.numerator = numerator;
        this.denominator = denominator;
        this.dot = false;
    }

    public TimeSignatureDto(int numerator, int denominator, boolean dot) {
        this.numerator = numerator;
        this.denominator = denominator;
        this.dot = dot;
    }
}
