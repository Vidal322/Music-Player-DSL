# ELS Project

For this project, you need to [install Gradle](https://gradle.org/install/)

## Project setup

Copy your source files to the ``src`` folder, and your JUnit test files to the ``test`` folder.

## Compile and Running

To compile and install the program, run ``gradle installDist``. This will compile your classes and create a launcher script in the folder ``build/install/els2025/bin``. For convenience, there are two script files, one for Windows (``els2025.bat``) and another for Linux (``els2025``), in the root of the repository, that call these scripts.

After compilation, tests will be automatically executed, if any test fails, the build stops. If you want to ignore the tests and build the program even if some tests fail, execute Gradle with flags "-x test".

When creating a Java executable, it is necessary to specify which class that contains a ``main()`` method should be entry point of the application. This can be configured in the Gradle script with the property ``mainClassName``, which by default has the value ``pt.up.fe.els2025.Main``.

## Test

To test the program, run ``gradle test``. This will execute the build, and run the JUnit tests in the ``test`` folder. If you want to see output printed during the tests, use the flag ``-i`` (i.e., ``gradle test -i``).
You can also see a test report by opening ``build/reports/tests/test/index.html``.

## Deliveries

### First Delivery

#### Semantic Model

Our music DSL is designed around a **clear semantic model** that captures the structure of a musical sequence in a way that is both human-readable and machine-parsable. The main concepts are:

- **Tracks**: Each track corresponds to an instrument and contains a sequence of notes.
- **Notes**: Represented in a compact notation combining **pitch, octave, duration, and velocity**. For example, `C4:1/4@80` represents a quarter note C in the 4th octave with a velocity of 80.
- **Chords**: Multiple notes can be played simultaneously using the `&` symbol, e.g., `C4&E4&G4:1/2@90` represents a triad held for half a note.
- **Rests**: Silences are represented using `R` with a duration, e.g., `R:1/4`.
- **Dotted Notes**: Durations can be dotted by appending a `.` to the duration, e.g., `C4:1/4.` represents a quarter note plus half of its value (3/8 note).
- **Timing and Velocity**: Each note or chord has an associated start time (computed sequentially) and a velocity that represents how hard the note is played.
- ~~**Measures (optional)**: Internally, sequences can be organized into measures, but the language allows a flat list of notes for simplicity.~~

This semantic model allows expressive music notation while keeping the language **simple, human-friendly, and extensible**, supporting chords, rests, dotted notes, and multiple simultaneous voices.

---

#### Configuration File

The configuration file for our music DSL is a **JSON-based representation** of a musical sequence. Its structure reflects the semantic model:

```json
{
  "sequence": {
    "ticksPerQuarterNote": 16,
    "bpm": 120,
    "timeSignature": "4/4",
    "tracks": [
      {
        "instrument": "acoustic_grand_piano",
        "program": 0,
        "notes": [
          "C4:1/4@80",
          "E4&G4&C5:1/2@90",
          "R:1/4",
          "G4:1/8."
        ]
      }
    ]
  }
}
