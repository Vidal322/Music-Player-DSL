grammar ExternalDsl

// -------- Music Composition DSL --------
entry Sequence:
    SequenceOptions=SequenceOptions?
    Tracks+=(Track)+;

// -------- Music Elements --------
Track:
    'track' name=ID
        TrackOptions=TrackOptions?
        Measures+=Measure+;

Measure:
    RepetitionStart=':'? RepetitionEnding=Ending? 
    elements+=(Event | Tuplet)+ 
    RepetitionEnd=RepetitionEnd? '|';

RepetitionEnd:
    ':' repeatTimes=INT?;

Ending:
    '-' endNumber=INT '-';

Tuplet: // Eg. triplet syntax, { C D E }3
    '{' events+=Event+ '}' tuple=INT;

Event:
    content=(Chord | Arpeggio | Note | Rest)
    duration=(FRACTION|INT)?
    isDotted?='.'?
    isTied?='->'?;

Chord:
    notes+=AtomNote ('_' notes+=AtomNote)+;

Arpeggio:
    notes+=AtomNote ('~' notes+=AtomNote)+;

Note:
    note=AtomNote;

AtomNote: // Raw note string (C#, D5, ...)
    val=NOTE;

Rest:
    rest='R';

// -------- Music Options --------   
SequenceOptions:
    'options' 
    (
        bpm=Bpm |
        timeSignature=TimeSignature
    )*;

TrackOptions:
    'options'
    (
        instrument=Instrument |
        defaultKeySignature=KeySignature |
        defaultVelocity=Velocity |
        defaultNoteDuration=DefaultNoteDuration |
        defaultOctave=DefaultOctave 
    )*;

// -------- Simple Options --------
Instrument:
    'instrument' name=ID;

Bpm:
    'bpm' value=INT;

TimeSignature:
    'time' fraction=FRACTION;

KeySignature:
    'key' name=NOTE;

Velocity:
    'velocity' value=INT;

DefaultNoteDuration:
    'defaultDuration' value=INT;

DefaultOctave:
    'defaultOctave' value=INT;

// -------- Terminals --------
hidden terminal WS: /\s+/;
terminal NOTE: /=?[A-G](?:#|b)?[+\-]?\d*/;
terminal ID: /[a-zA-Z][\w_]*/;
terminal FRACTION: /[1-9]+\/[1-9]+/;
terminal INT returns number: /[0-9]+/;
terminal STRING: /"(\\.|[^"\\])*"|'(\\.|[^'\\])*'/;

hidden terminal ML_COMMENT: /\/\*[\s\S]*?\*\//;
hidden terminal SL_COMMENT: /\/\/[^\n\r]*/;