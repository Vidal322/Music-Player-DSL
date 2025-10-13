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

## 🧠 Project Overview

This project implements a **Domain-Specific Language (DSL)** for describing simple musical pieces using the **chromatic scale** (12 semitones) and correctly transforming them into playable MIDI sequences.

The DSL is defined as a **JSON configuration** with embedded **compact musical notation** that supports:
- Notes (`C`, `D#`, `Bb`, etc.)
- Durations (`1`, `1/2`, `1/4`, dotted values)
- Rests (`R`)
- Chords (using `&`)
- Velocity (intensity, `@value`)
- Multiple instruments (tracks)
- Configurable tempo (`bpm`) and time signature

---

## 🎵 How Notes, Durations, and Rests Are Represented

Each **note** is written in a compact format combining:

```
<Note><Accidental><Octave><:Duration>.@Dot
```

Examples:

|       DSL          |             Meaning                     |
|--------------------|-----------------------------------------|
| `C4:1/4@90`        | Quarter note C, 4th octave, velocity 90 |
| `F#5:1/2.`         | Half note F#, dotted (adds 50% duration)|
| `Bb3:1`            | Whole note B flat, octave 3             |
| `R:1/4`            | Quarter rest (silence)                  |
| `C4&E4&G4:1/2@100` | C major triad chord, half note          |

**Rests** use `R` in place of a note name.  
All events are played sequentially unless grouped into chords using `&`.

---

## 🎚️ Octaves

- supports the **full MIDI pitch range (0–127)**.
- Default middle C (`C4`) = MIDI note **60**.
- Octaves are absolute unless prefixed with `+` or `-` for relative offset.

| Notation | Meaning | MIDI Pitch |
|-----------|----------|-------------|
| `C4` | middle C | 60 |
| `C5` | one octave higher | 72 |
| `C+1` | relative +1 octave from default | 72 |
| `C-1` | relative -1 octave from default | 48 |

---



#### Semantic Model

Our music DSL is designed around a **clear semantic model** that captures the structure of a musical sequence in a way that is both human-readable and machine-parsable. The main concepts are:

- **Tracks**: Each track corresponds to an instrument and contains a sequence of notes.
- **Notes**: Represented in a compact notation combining **pitch, octave, duration, and velocity**. For example, `C4:1/4@80` represents a quarter note C in the 4th octave with a velocity of 80.
- **Chords**: Multiple notes can be played simultaneously using the `&` symbol, e.g., `C4&E4&G4:1/2@90` represents a triad held for half a note.
- **Rests**: Silences are represented using `R` with a duration, e.g., `R:1/4`.
- **Dotted Notes**: Durations can be dotted by appending a `.` to the duration, e.g., `C4:1/4.` represents a quarter note plus half of its value (3/8 note).
- **Timing and Velocity**: Each note or chord has an associated start time (computed sequentially) and a velocity that represents how hard the note is played.

This semantic model allows expressive music notation while keeping the language **simple, human-friendly, and extensible**, supporting chords, rests, dotted notes, and multiple simultaneous voices.

---

## ⚙️ Defaults
In future work we are planning on implementing default definition. For now we are using predefined ones
as listed below:

| Property | Default | Description |
|-----------|----------|-------------|
| **Octave** | 4 | Default middle C reference |
| **Velocity** | 80 | Default intensity if not specified |
| **Duration** | 1 (whole note) | Default length when unspecified |
| **Instrument Program** | 0 (Acoustic Grand Piano) | Standard General MIDI program |
| **Ticks per Quarter Note** | 16 | MIDI time resolution |
| **BPM** | 120 | Default tempo |
| **Time Signature** | 4/4 | Default measure structure |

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
```
## Limitations

For this checkpoint we opted to add some limitations including:

| Feature                      | Status | Description                           |
| ---------------------------- |--------| ------------------------------------- |
| **Repeats**                  | No     | Not implemented yet. |
| **Ties (note continuation)** | No     | Not yet supported.                    |
| **Tempo changes mid-track**  | No     | Only global tempo supported.          |
| **Multiple dots**            | N      | Only one dotted duration (`.`).       |
| **Error handling**           | Y/N    | Basic validation only.                |


---


## Structure of the project
The project is structured as follows

```sh
    src/
    └── pt/up/fe/els2025
    ├── dsl/           # DSL parser and DTOs
    ├── engine/        # Expander and validator logic
    ├── midi/          # MIDI sequence creation and playback
    ├── sequences/     # Example input files
    ├── notation.txt   # DSL grammar and syntax summary
    └── Player.java    # Program entry point
```

We have separated each responsibility into different modules in order to make it testable as follows:


The Parser inside the dsl module resorts to DTOs to store the json objects as java classes.
These sequence DTOs will later be expanded and validated (not used for this checkpoint) into a
flattened version of the notes, which will be transformed into midiEvents later by the midiHandler.

DSL (Json) -> Parser -> Expander/Validator -> Midi


| Module             | Description                                                                  |
| ------------------ | ---------------------------------------------------------------------------- |
| `Parser.java`      | Reads JSON, parses notation using regex, converts to `SequenceDto`.          |
| `Expander.java`    | Computes start and end ticks for each event (tick-based timeline).           |
| `MidiHandler.java` | Converts `FlattenedSequence` to MIDI and sends it to the system synthesizer. |
| `Player.java`      | Main entry point for parsing, expanding, and playing a sequence.             |




### Classes description

| Concept           | Description                                                     |
| ----------------- | --------------------------------------------------------------- |
| **Sequence**      | The root entity; defines tempo, timing, and all tracks.         |
| **Track**         | Contains a list of measures or note strings for one instrument. |
| **Measure**       | Grouping of events (notes, rests, chords).                      |
| **Event**         | Abstract class for any musical event.                           |
| **NoteEvent**     | A single note or chord.                                         |
| **RestEvent**     | A silence of specific duration.                                 |
| **FlattenedNote** | Runtime representation with absolute tick values.               |

---

# Cheat sheet
| **Element**            | **Syntax**                                | **Example**                    | **Meaning / Notes**                                         |
| ---------------------- | ----------------------------------------- | ------------------------------ | ----------------------------------------------------------- |
| **Note**               | `A–G` with optional `#` or `b` and octave | `C4`, `F#5`, `Bb3`             | Basic note name and octave (C4 = middle C)                  |
| **Relative Octave**    | `+` / `-` followed by number              | `C+1`, `A-2`                   | Shifts octave relative to default (C4 = base)               |
| **Duration**           | `:<number>` or `:<num/den>`               | `C4:1/4`, `D4:1/8`             | Fraction of a whole note (1 = whole, 1/2 = half, etc.)      |
| **Dotted Note**        | append `.` after duration                 | `C4:1/4.`                      | Adds 50% of duration (e.g., quarter → dotted quarter = 3/8) |
| **Velocity**           | `@<1–127>`                                | `E4@90`, `G4:1/4@110`          | Loudness or intensity (default = 80)                        |
| **Rest**               | `R` + duration                            | `R:1/2`, `R:1/4.`              | Silence for given duration                                  |
| **Chord**              | Notes joined with `&`                     | `C4&E4&G4:1/2@100`             | All notes played simultaneously for same duration           |
| **Repeats**            | *(not supported yet)*                     | –                              | Will use `"repeat": {"start": true}` / `"end": true` later  |
| **Default Values**     | implicit when omitted                     | `C4` = duration 1, velocity 80 | Missing parts fall back to defaults                         |

---