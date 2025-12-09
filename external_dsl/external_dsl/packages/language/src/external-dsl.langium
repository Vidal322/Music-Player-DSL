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
    RepetitionStart=':'? RepetitionEnding=Ending? Events+=Event+ RepetitionEnd=RepetitionEnd? '|';

RepetitionEnd:
    ':'repeatTimes=INT?;

Ending:
    '-'endNumber=INT'-';

Event:
    event=(Note | Rest) duration=(FRACTION|INT)?;

Note:
    note=NOTE;

Rest:
    rest='R';

// -------- Music Options --------   
SequenceOptions:
    'options' 
    (
        bpm=Bpm |
        timeSignature=TimeSignature
    )*;

TrackOptions: // TODO ensure just one assignment per option in validator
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
    'key' name=ID;

Velocity:
    'velocity' value=INT;

DefaultNoteDuration:
    'defaultDuration' value=INT;

DefaultOctave:
    'defaultOctave' value=INT;

// -------- Terminals --------
hidden terminal WS: /\s+/;
terminal NOTE: /=?[A-G](?:#|b)?[+\-]?\d*/;
terminal ID: /[_a-zA-Z][\w_]*/;
terminal FRACTION: /[1-9]+\/[1-9]+/;
terminal INT returns number: /[0-9]+/;
terminal STRING: /"(\\.|[^"\\])*"|'(\\.|[^'\\])*'/;

hidden terminal ML_COMMENT: /\/\*[\s\S]*?\*\//;
hidden terminal SL_COMMENT: /\/\/[^\n\r]*/;
