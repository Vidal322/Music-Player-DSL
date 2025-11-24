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
    Events+=Event* '|';

Event:
    Note | Rest;

Note:
    pitch=NOTE duration=DURATION;

Rest:
    'R' duration=DURATION;

// -------- Music Options --------   
SequenceOptions:
    'options' 
    (bpm=Bpm)?
    (timeSignature=TimeSignature)?;

TrackOptions:
    'options' 
    (instrument=Instrument)?
    (defaultKeySignature=KeySignature)?
    (defaultVelocity=Velocity)?
    (defaultNoteDuration=DefaultNoteDuration)?
    (defaultOctave=DefaultOctave)?;

// -------- Simple Options --------
Instrument:
    'instrument' name=ID;

Bpm:
    'bpm' value=INT;

TimeSignature:
    'time' numerator=INT '/' denominator=INT;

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
terminal ID: /[_a-zA-Z][\w_]*/;
terminal INT returns number: /[0-9]+/;
terminal STRING: /"(\\.|[^"\\])*"|'(\\.|[^'\\])*'/;
terminal NOTE: /[A-G](#|b)?[0-8]/; // TODO same regex as in code
terminal DURATION: /whole|half|quarter|eighth|sixteenth/; // TODO words & fractions

hidden terminal ML_COMMENT: /\/\*[\s\S]*?\*\//;
hidden terminal SL_COMMENT: /\/\/[^\n\r]*/;
