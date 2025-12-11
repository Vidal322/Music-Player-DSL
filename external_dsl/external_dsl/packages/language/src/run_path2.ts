// scripts/run-mydsl.ts
import { readFileSync } from "fs";
import { NodeFileSystem } from "langium/node";
import { createExternalDslServices } from "./external-dsl-module.js";
import {
  isSequence,
  Sequence,
  Track,
  Measure,
  isEvent,
  Event,
  isNote,
  Note,
  isChord,
  Chord,
  isArpeggio,
  Arpeggio,
  isRest,
  Rest,
  isTuplet,
  Tuplet,
  AtomNote,
} from "./generated/ast.js";
import { URI } from "vscode-uri";

import path from "path";
import { fileURLToPath } from "url";
import fs from "fs";
import java from "java";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// Configure java async options BEFORE importing any classes
java.asyncOptions = {
  asyncSuffix: undefined,
  syncSuffix: "",
  promiseSuffix: "Promise",
};

// Configure classpath
const jarFolderPath = path.join(__dirname, "../../../", "java_binaries/lib");
console.log("Loading JARs from:", jarFolderPath);

const files = fs.readdirSync(jarFolderPath);
for (const file of files) {
  if (file.endsWith(".jar")) {
    const jarPath = path.join(jarFolderPath, file);
    console.log("Adding to classpath:", jarPath);
    java.classpath.push(jarPath);
  }
}

// Import Java classes
const Music = java.import("pt.up.fe.els2025.dsl.fluent.Music");
const MidiPlayer = java.import("pt.up.fe.els2025.midi.MidiPlayer");
console.log("Java classes imported");

// 1. Bootstrap Langium services (parser, validator, workspace, etc.)
const services = createExternalDslServices(NodeFileSystem).ExternalDsl;

// 2. Read source file
const filePath = process.argv[2];
if (!filePath) {
  console.error("Usage: node run-mydsl.js <file.mydsl>");
  process.exit(1);
}
const source = readFileSync(filePath, "utf-8");

// 3. Create a document in the Langium workspace
const documents = services.shared.workspace.LangiumDocuments;
const document = documents.createDocument(URI.file(filePath), source);

// 4. Build the document (runs parser + validation)
await services.shared.workspace.DocumentBuilder.build([document], {
  validation: true,
});

if (document.diagnostics !== undefined && document.diagnostics.length > 0) {
  console.error("Errors:", document.diagnostics);
  process.exit(1);
}

function handleAtomNote(atomNote: AtomNote): string {
  return atomNote.val;
}

function handleNote(noteAst: Note, measureBuilder: any): any {
  const noteValue = handleAtomNote(noteAst.note);
  console.log(`    Note: ${noteValue}`);
  return measureBuilder.note(noteValue);
}

function handleChord(chordAst: Chord, measureBuilder: any): any {
  const noteValues = chordAst.notes.map((n) => handleAtomNote(n));
  console.log(`    Chord: ${noteValues.join(", ")}`);
  return measureBuilder.chord(...noteValues);
}

function handleArpeggio(arpAst: Arpeggio, measureBuilder: any): any {
  const noteValues = arpAst.notes.map((n) => handleAtomNote(n));
  console.log(`    Arpeggio: ${noteValues.join(", ")}`);
  return measureBuilder.arpeggio(...noteValues);
}

function handleRest(restAst: Rest, measureBuilder: any): any {
  console.log(`    Rest`);
  return measureBuilder.rest();
}

function parseDuration(duration: string | number): number {
  if (typeof duration === 'number') {
    return duration;
  }
  if (typeof duration === 'string' && duration.includes('/')) {
    const [num, den] = duration.split('/').map(Number);
    return num / den;
  }
  return Number(duration);
}

function handleEvent(eventAst: Event, measureBuilder: any): any {
  let eventBuilder: any;

  if (isNote(eventAst.content)) {
    eventBuilder = handleNote(eventAst.content as Note, measureBuilder);
  } else if (isChord(eventAst.content)) {
    eventBuilder = handleChord(eventAst.content as Chord, measureBuilder);
  } else if (isArpeggio(eventAst.content)) {
    eventBuilder = handleArpeggio(eventAst.content as Arpeggio, measureBuilder);
  } else if (isRest(eventAst.content)) {
    eventBuilder = handleRest(eventAst.content as Rest, measureBuilder);
  }

  if (eventBuilder && (eventAst.duration || eventAst.isDotted)) {
    
    let numericDuration = eventAst.duration ? parseDuration(eventAst.duration) : 1.0;

    if (eventAst.isDotted) {
        numericDuration *= 1.5;
    }

    console.log(`      Duration: ${numericDuration} (Raw: ${eventAst.duration}, Dotted: ${eventAst.isDotted})`);
    eventBuilder = eventBuilder.beats(numericDuration);
  }

  if (eventBuilder && eventAst.isTied) {
      console.log(`      Tie ->`);
      eventBuilder = eventBuilder.tie();
  }

  if (eventBuilder) {
    return eventBuilder.add();
  }

  return measureBuilder;
}

function handleTuplet(tupletAst: Tuplet, measureBuilder: any): any {
  console.log(`    Tuplet (${tupletAst.tuple})`);
  const tupletBuilder = measureBuilder.triplet();

  const collectedPitches: string[] = [];
  let detectedDuration: number | null = null;
  
  for (const event of tupletAst.events) {
    if (isEvent(event)) {
      const eventContent = (event as Event).content;

      if (isNote(eventContent)) {
        const noteValue = handleAtomNote((eventContent as any).note);
        collectedPitches.push(noteValue);
      }

      if (detectedDuration === null && ((event as Event).duration || (event as Event).isDotted)) {
         let base = (event as Event).duration ? parseDuration((event as Event).duration!) : 1.0;
         
         if ((event as Event).isDotted) {
             base *= 1.5;
         }
         detectedDuration = base;
      }
    }
  }

  if (detectedDuration !== null) {
      console.log(`      Base beat: ${detectedDuration}`);
      tupletBuilder.beats(detectedDuration);
  }

  if (collectedPitches.length > 0) {
      console.log(`      Pitches: ${collectedPitches.join(", ")}`);
      tupletBuilder.pitches(...collectedPitches);
  }

  return tupletBuilder.add();
}

function handleMeasure(measureAst: Measure, trackBuilder: any): any {
  console.log(`  Measure`);
  const measureBuilder = trackBuilder.measure();

  if (measureAst.RepetitionStart) {
    console.log(`    Repeat Start`);
    measureBuilder.repeatStart();
  }

  let currentMeasureBuilder = measureBuilder;
  for (const element of measureAst.elements) {
    if (isEvent(element)) {
      currentMeasureBuilder = handleEvent(element as Event, currentMeasureBuilder);
    } else if (isTuplet(element)) {
      currentMeasureBuilder = handleTuplet(element as Tuplet, currentMeasureBuilder);
    }
  }

  if (measureAst.RepetitionEnd) {
    const repeatTimes = measureAst.RepetitionEnd.repeatTimes || 2;
    console.log(`    Repeat End (${repeatTimes}x)`);
    currentMeasureBuilder.repeatEnd(repeatTimes);
  }

  if (measureAst.RepetitionEnding) {
    console.log(`    Ending ${measureAst.RepetitionEnding.endNumber}`);
    currentMeasureBuilder.ending(measureAst.RepetitionEnding.endNumber);
  }
  return currentMeasureBuilder.endMeasure();
}

function handleTrack(trackAst: Track, sequenceBuilder: any): any {
  console.log(`\nTrack: ${trackAst.name}`);
  const trackBuilder = sequenceBuilder.track();

  if (trackAst.TrackOptions) {
    if (trackAst.TrackOptions.instrument) {
      console.log(`  Instrument: ${trackAst.TrackOptions.instrument.name}`);
      trackBuilder.instrument(trackAst.TrackOptions.instrument.name);
    }
    if (trackAst.TrackOptions.defaultKeySignature) {
      console.log(`  Key: ${trackAst.TrackOptions.defaultKeySignature.name}`);
      trackBuilder.key(trackAst.TrackOptions.defaultKeySignature.name);
    }
    if (trackAst.TrackOptions.defaultVelocity) {
      console.log(`  Velocity: ${trackAst.TrackOptions.defaultVelocity.value}`);
      trackBuilder.velocity(trackAst.TrackOptions.defaultVelocity.value);
    }
    if (trackAst.TrackOptions.defaultOctave) {
      console.log(`  Octave: ${trackAst.TrackOptions.defaultOctave.value}`);
      trackBuilder.baseOctave(trackAst.TrackOptions.defaultOctave.value);
    }
  }

  let currentTrackBuilder = trackBuilder;
  for (const measure of trackAst.Measures) {
    currentTrackBuilder = handleMeasure(measure, currentTrackBuilder);
  }

  return currentTrackBuilder.endTrack();
}

function handleSequence(seqAst: Sequence): any {
  console.log(`\nSequence`);
  const sequenceBuilder = Music.sequence();

  if (seqAst.SequenceOptions) {
    if (seqAst.SequenceOptions.bpm) {
      console.log(`  BPM: ${seqAst.SequenceOptions.bpm.value}`);
      sequenceBuilder.bpm(seqAst.SequenceOptions.bpm.value);
    }
    if (seqAst.SequenceOptions.timeSignature) {
      console.log(`  Time Signature: ${seqAst.SequenceOptions.timeSignature.fraction}`);
      const [num, den] = seqAst.SequenceOptions.timeSignature.fraction.split('/').map(Number);
      sequenceBuilder.timeSig(num, den);
    }
  }

  for (const track of seqAst.Tracks) {
    handleTrack(track, sequenceBuilder);
  }

  console.log(`\nBuilding Sequence DTO...`);
  return sequenceBuilder.build();
}

// 5. Access the AST root and build SequenceDto
const root = document.parseResult.value as any;

let sequenceDto: any = null;

if (isSequence(root)) {
  try {
    sequenceDto = handleSequence(root as Sequence);
    console.log(`\nSequence DTO created`);
  } catch (e) {
    console.error('Error building sequence:', e);
    process.exit(1);
  }
}

// 6. Play the sequence
if (sequenceDto) {
  try {
    console.log(`\nPlaying sequence...`);
    MidiPlayer.play(sequenceDto);
    console.log('Done');
  } catch (e) {
    console.error('Error playing:', e);
    process.exit(1);
  }
} else {
  console.error("No sequence DTO");
  process.exit(1);
}
