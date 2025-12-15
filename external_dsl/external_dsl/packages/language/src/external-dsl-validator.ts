import type { ValidationAcceptor, ValidationChecks } from 'langium';

import type {
    ExternalDslAstType,
    Sequence,
    Track,
    Measure,
    Event,
    Tuplet,
    AtomNote
} from './generated/ast.js';

import type { ExternalDslServices } from './external-dsl-module.js';

/**
 * Register custom validation checks.
 */
export function registerValidationChecks(services: ExternalDslServices) {
    const registry = services.validation.ValidationRegistry;
    const validator = new ExternalDslValidator();

    const checks: ValidationChecks<ExternalDslAstType> = {
        Sequence: validator.checkSequence.bind(validator),
        Track: validator.checkTrack.bind(validator)
    };

    registry.register(checks, validator);
}

type TimeSig = { numerator: number; denominator: number };

export class ExternalDslValidator {


    checkSequence(seq: Sequence, accept: ValidationAcceptor): void {
        if (!seq.Tracks || seq.Tracks.length === 0) {
            accept('error', 'No tracks defined.', { node: seq, property: 'Tracks' });
            return;
        }

        // Unique track names
        const seen = new Set<string>();
        for (const t of seq.Tracks) {
            const name = (t as any).name as string | undefined;
            if (name) {
                if (seen.has(name)) {
                    accept('error', `Duplicate track name '${name}'. Track names must be unique.`, { node: t, property: 'name' as any });
                } else {
                    seen.add(name);
                }
            }
        }

        const bpm = this.getSequenceBpm(seq);
        if (bpm !== undefined && bpm <= 0) {
            accept('error', `bpm must be > 0 (got ${bpm}).`, { node: seq, property: 'SequenceOptions' as any });
        }

        const ts = this.getSequenceTimeSignature(seq);
        if (ts) {
            this.validateTimeSignature(ts, accept, seq);
        } else {
            accept('error', 'No time signature specified; defaulting to 4/4 for editor-time checks.', { node: seq, property: 'SequenceOptions' as any });
        }
    }

    checkTrack(track: Track, accept: ValidationAcceptor): void {
        // Track must have measures
        const measures = track.Measures ?? [];
        if (measures.length === 0) {
            accept('warning', `Track '${(track as any).name ?? ''}' has no measures.`, { node: track, property: 'Measures' as any });
            return;
        }

        const defaults = this.getTrackDefaults(track);

        if (defaults.defaultVelocity !== undefined) {
            if (defaults.defaultVelocity < 1 || defaults.defaultVelocity > 127) {
                accept('error', `velocity must be in 1..127 (got ${defaults.defaultVelocity}).`, { node: track, property: 'TrackOptions' as any });
            }
        }

        if (defaults.defaultDuration !== undefined) {
            if (defaults.defaultDuration <= 0) {
                accept('error', `defaultDuration must be > 0 (got ${defaults.defaultDuration}).`, { node: track, property: 'TrackOptions' as any });
            }
        }

        if (defaults.defaultOctave !== undefined) {
            if (!this.isOctaveInBounds(defaults.defaultOctave)) {
                accept('error', `defaultOctave out of bounds (got ${defaults.defaultOctave}). Expected -1..9.`, { node: track, property: 'TrackOptions' as any });
            }
        }

        this.checkTrackRepeats(track, accept);

        // Measure fill + note literal validations require time signature
        const seq = this.findRootSequence(track);
        const ts = seq ? (this.getSequenceTimeSignature(seq) ?? { numerator: 4, denominator: 4 }) : { numerator: 4, denominator: 4 };
        const beatsPerMeasure = ts.numerator * (4.0 / ts.denominator);

        // Validate measures: total beats, note literals -> MIDI range, etc.
        for (let i = 0; i < measures.length; i++) {
            const m = measures[i];
            this.checkMeasureTimingAndLiterals(m, accept, {
                beatsPerMeasure,
                defaultDurationBeats: defaults.defaultDuration ?? 1,
                defaultOctave: defaults.defaultOctave
            });
        }
    }

    // ------------------------------
    // Repeats (Track-level)
    // ------------------------------

    private checkTrackRepeats(track: Track, accept: ValidationAcceptor): void {
        const measures = track.Measures ?? [];
        if (measures.length === 0) return;

        let repeatOpen = false;
        let repeatClosed = false;
        let startIndex = -1;

        let repeatTimes = 2;
        const endings = new Set<number>();

        const errorAtMeasure = (m: Measure, message: string, property?: keyof Measure) => {
            accept('error', message, { node: m, property: property as any });
        };

        const warnAtMeasure = (m: Measure, message: string, property?: keyof Measure) => {
            accept('warning', message, { node: m, property: property as any });
        };

        const measureNo = (i: number) => i + 1;

        const finalizeRepeat = (reportOn: Measure) => {
            if (endings.size > 0) {
                if (endings.size !== repeatTimes) {
                    errorAtMeasure(
                        reportOn,
                        `Repeat starting at measure ${measureNo(startIndex)} has times=${repeatTimes} but found ${endings.size} distinct ending(s): ${Array.from(endings).sort((a, b) => a - b).join(', ')}`,
                        'RepetitionEnding'
                    );
                }
                if (repeatTimes > 1 && !endings.has(1)) {
                    errorAtMeasure(
                        reportOn,
                        `Repeat starting at measure ${measureNo(startIndex)} has times=${repeatTimes} but has no ending 1.`,
                        'RepetitionEnding'
                    );
                }
                for (let n = 1; n <= repeatTimes; n++) {
                    if (!endings.has(n)) {
                        errorAtMeasure(
                            reportOn,
                            `Repeat starting at measure ${measureNo(startIndex)} expects ending ${n} (times=${repeatTimes}) but it was not provided.`,
                            'RepetitionEnding'
                        );
                    }
                }
            } else {
                if (repeatTimes > 1) {
                    warnAtMeasure(
                        reportOn,
                        `Repeat starting at measure ${measureNo(startIndex)} has times=${repeatTimes} but no endings were defined.`,
                        'RepetitionEnd'
                    );
                }
            }
        };

        for (let i = 0; i < measures.length; i++) {
            const m = measures[i];

            const isStart = !!m.RepetitionStart; 
            const isEnd = !!m.RepetitionEnd;     
            const endingNum = m.RepetitionEnding?.endNumber ?? 0;
            const hasEnding = endingNum > 0;

            if (hasEnding && !repeatOpen) {
                errorAtMeasure(m, `ending(${endingNum}) appears but we are not inside a repeat.`, 'RepetitionEnding');
            }
            if (hasEnding && repeatOpen && !repeatClosed) {
                errorAtMeasure(m, `ending(${endingNum}) appears before the repeatEnd of its repeat.`, 'RepetitionEnding');
            }
            if (isEnd && !repeatOpen) {
                errorAtMeasure(m, `repeatEnd appears but no repeatStart is open.`, 'RepetitionEnd');
            }
            if (isStart && repeatOpen && !repeatClosed) {
                errorAtMeasure(
                    m,
                    `repeatStart appears, but previous repeat starting at measure ${measureNo(startIndex)} has no repeatEnd (nested repeats not supported).`,
                    'RepetitionStart'
                );
            }

            if (isStart && repeatOpen && repeatClosed) {
                finalizeRepeat(m);
                repeatOpen = false;
                repeatClosed = false;
                startIndex = -1;
                repeatTimes = 2;
                endings.clear();
            }

            if (isStart && !repeatOpen) {
                repeatOpen = true;
                repeatClosed = false;
                startIndex = i;
                repeatTimes = 2;
                endings.clear();
            }

            if (isEnd && repeatOpen) {
                if (repeatClosed) {
                    errorAtMeasure(m, `repeatEnd appears but this repeat was already closed.`, 'RepetitionEnd');
                }
                repeatClosed = true;

                const timesFromAst = m.RepetitionEnd?.repeatTimes ?? 0;
                repeatTimes = timesFromAst > 0 ? timesFromAst : 2;

                if (repeatTimes <= 1) {
                    errorAtMeasure(m, `repeatEnd.repeatTimes must be >= 2 (got ${repeatTimes}).`, 'RepetitionEnd');
                }
            }

            if (hasEnding && repeatOpen && repeatClosed) {
                if (endingNum < 1) {
                    errorAtMeasure(m, `Ending number must be >= 1 (got ${endingNum}).`, 'RepetitionEnding');
                } else if (endingNum > repeatTimes) {
                    errorAtMeasure(m, `ending(${endingNum}) is greater than repeat times (${repeatTimes}).`, 'RepetitionEnding');
                } else {
                    endings.add(endingNum);
                }
            }
        }

        if (repeatOpen && !repeatClosed) {
            const startMeasure = measures[startIndex];
            errorAtMeasure(
                startMeasure,
                `repeatStart at measure ${measureNo(startIndex)} has no matching repeatEnd.`,
                'RepetitionStart'
            );
        }

        if (repeatOpen && repeatClosed) {
            finalizeRepeat(measures[measures.length - 1]);
        }
    }


    private checkMeasureTimingAndLiterals(
        m: Measure,
        accept: ValidationAcceptor,
        ctx: {
            beatsPerMeasure: number;
            defaultDurationBeats: number;
            defaultOctave?: number;
        }
    ): void {
        const eps = 1e-6;
        const hardOver = 1e-3;

        const totalBeats = this.measureTotalBeats(m, accept, ctx);

        if (totalBeats > ctx.beatsPerMeasure + eps) {
            const over = totalBeats - ctx.beatsPerMeasure;
            if (over > hardOver) {
                accept('error', `Measure exceeds time signature: total=${totalBeats.toFixed(6)} beats > ${ctx.beatsPerMeasure.toFixed(6)} beats.`, { node: m, property: 'elements' as any });
            } else {
                accept('warning', `Measure slightly exceeds beats per measure (floating error?): total=${totalBeats.toFixed(6)} > ${ctx.beatsPerMeasure.toFixed(6)}.`, { node: m, property: 'elements' as any });
            }
        } else if (totalBeats + eps < ctx.beatsPerMeasure) {
            accept('warning', `Measure underfilled: total=${totalBeats.toFixed(6)} beats < ${ctx.beatsPerMeasure.toFixed(6)} beats.`, { node: m, property: 'elements' as any });
        }
    }

    private measureTotalBeats(
        m: Measure,
        accept: ValidationAcceptor,
        ctx: {
            defaultDurationBeats: number;
            defaultOctave?: number;
        }
    ): number {
        const els = (m as any).elements as Array<Event | Tuplet> | undefined;
        if (!els || els.length === 0) return 0;

        let sum = 0;
        for (const el of els) {
            if (this.isTuplet(el)) {
                sum += this.tupletBeats(el as Tuplet, accept, ctx);
            } else {
                sum += this.eventBeats(el as Event, accept, ctx);
            }
        }
        return sum;
    }

    private tupletBeats(
        tuplet: Tuplet,
        accept: ValidationAcceptor,
        ctx: { defaultDurationBeats: number; defaultOctave?: number }
    ): number {
        const tupleN = (tuplet as any).tuple as number | undefined;

        if (!tupleN || tupleN < 2) {
            accept('error', `Tuplet value must be >= 2 (got ${tupleN ?? 'missing'}).`, { node: tuplet, property: 'tuple' as any });
        }

        const events = (tuplet as any).events as Event[] | undefined;
        if (!events || events.length === 0) {
            accept('error', `Tuplet must contain at least one event.`, { node: tuplet, property: 'events' as any });
            return 0;
        }

        let rawSum = 0;
        for (const e of events) {
            rawSum += this.eventBeats(e, accept, ctx);
        }

        const n = tupleN && tupleN >= 2 ? tupleN : 3;
        const scale = (n - 1) / n;

        return rawSum * scale;
    }

    private eventBeats(
        e: Event,
        accept: ValidationAcceptor,
        ctx: { defaultDurationBeats: number; defaultOctave?: number }
    ): number {
        this.validateEventNotes(e, accept, ctx);

        const dur = (e as any).duration as (number | string | undefined);
        let beats = this.durationToBeats(dur, ctx.defaultDurationBeats, accept, e);

        // Dotted notes
        if ((e as any).isDotted) {
            beats *= 1.5;
        }

        return beats;
    }

    private durationToBeats(
        dur: number | string | undefined,
        defaultBeats: number,
        accept: ValidationAcceptor,
        nodeForError: any
    ): number {
        if (dur === undefined || dur === null) return defaultBeats;

        if (typeof dur === 'number') {
            if (dur <= 0) {
                accept('error', `Duration must be > 0 (got ${dur}).`, { node: nodeForError, property: 'duration' as any });
                return defaultBeats;
            }
            return dur;
        }

        const f = this.parseFraction(dur);
        if (f === undefined || f <= 0) {
            accept('error', `Invalid fraction duration '${dur}'. Expected something like 1/2.`, { node: nodeForError, property: 'duration' as any });
            return defaultBeats;
        }
        return f;
    }

    private validateEventNotes(
        e: Event,
        accept: ValidationAcceptor,
        ctx: { defaultOctave?: number }
    ): void {
        const content = (e as any).content as any;

        if (!content) return;

        const atomNotes: AtomNote[] = [];

        if (Array.isArray((content as any).notes)) {
            atomNotes.push(...((content as any).notes as AtomNote[]));
        }
        if ((content as any).note) {
            atomNotes.push((content as any).note as AtomNote);
        }

        for (const an of atomNotes) {
            this.validateAtomNote(an, accept, ctx);
        }
    }

    private validateAtomNote(
        an: AtomNote,
        accept: ValidationAcceptor,
        ctx: { defaultOctave?: number }
    ): void {
        const raw = (an as any).val as string | undefined;
        if (!raw) return;

        const parsed = this.parseNoteLiteral(raw);
        if (!parsed.ok) {
            accept('error', parsed.error, { node: an as any, property: 'val' as any });
            return;
        }

        let octave: number | undefined;

        // If explicitly parsed octave has a sign (isRelative), add to default
        if (parsed.octave !== undefined) {
            if (parsed.isRelative && ctx.defaultOctave !== undefined) {
                octave = ctx.defaultOctave + parsed.octave;
            } else {
                octave = parsed.octave;
            }
        } else {
            // No explicit octave -> default
            octave = ctx.defaultOctave;
        }

        if (octave === undefined && ctx.defaultOctave === undefined) {
            accept('warning', `Note '${raw}' has no octave and no defaultOctave is set; pitch-to-MIDI validation skipped.`, { node: an as any, property: 'val' as any });
            return;
        }

        if (octave === undefined) return;

        if (!this.isOctaveInBounds(octave)) {
            accept('error', `Octave out of bounds for note '${raw}' (resolved octave=${octave}). Expected -1..9.`, { node: an as any, property: 'val' as any });
            return;
        }

        const midi = this.noteToMidi(parsed.letter, parsed.accidental, octave);
        if (midi < 0 || midi > 127) {
            accept('error', `Note '${raw}' resolves to MIDI pitch ${midi}, which is outside 0..127.`, { node: an as any, property: 'val' as any });
        }
    }


    private parseNoteLiteral(raw: string): { ok: true; letter: string; accidental: -1 | 0 | 1; octave?: number, isRelative: boolean } | { ok: false; error: string } {
        // Grammar NOTE: /=?[A-G](?:#|b)?[+\-]?\d*/
        const s = raw.startsWith('=') ? raw.slice(1) : raw;

        const m = /^([A-G])(#|b)?([+\-])?(\d*)$/.exec(s);
        if (!m) {
            return { ok: false, error: `Invalid note literal '${raw}'.` };
        }

        const letter = m[1];
        const accStr = m[2];
        const sign = m[3];
        const digits = m[4];

        let accidental: -1 | 0 | 1 = 0;
        if (accStr === '#') accidental = 1;
        if (accStr === 'b') accidental = -1;

        if (sign && digits.length === 0) {
            return { ok: false, error: `Invalid note '${raw}': octave sign '${sign}' must be followed by digits.` };
        }

        let octave: number | undefined;
        if (digits.length > 0) {
            const n = Number((sign ?? '') + digits);
            if (!Number.isFinite(n) || !Number.isInteger(n)) {
                return { ok: false, error: `Invalid note '${raw}': octave is not an integer.` };
            }
            octave = n;
        }

        return { ok: true, letter, accidental, octave, isRelative: !!sign };
    }

    private noteToMidi(letter: string, accidental: -1 | 0 | 1, octave: number): number {
        const base = this.letterToSemitone(letter);
        return (octave + 1) * 12 + base + accidental;
    }

    private letterToSemitone(letter: string): number {
        switch (letter) {
            case 'C': return 0;
            case 'D': return 2;
            case 'E': return 4;
            case 'F': return 5;
            case 'G': return 7;
            case 'A': return 9;
            case 'B': return 11;
            default: return 0;
        }
    }

    private isOctaveInBounds(o: number): boolean {
        return o >= -1 && o <= 9;
    }

    private parseFraction(text: string): number | undefined {
        const m = /^([1-9]\d*)\/([1-9]\d*)$/.exec(text.trim());
        if (!m) return undefined;
        const a = Number(m[1]);
        const b = Number(m[2]);
        if (!Number.isFinite(a) || !Number.isFinite(b) || b === 0) return undefined;
        return a / b;
    }


    private validateTimeSignature(ts: TimeSig, accept: ValidationAcceptor, node: any): void {
        if (ts.numerator <= 0) {
            accept('error', `time numerator must be > 0 (got ${ts.numerator}).`, { node, property: 'SequenceOptions' as any });
        }
        const allowed = new Set([1, 2, 4, 8, 16, 32, 64]);
        if (!allowed.has(ts.denominator)) {
            accept('error', `time denominator must be one of 1,2,4,8,16,32,64 (got ${ts.denominator}).`, { node, property: 'SequenceOptions' as any });
        }
    }

    private getSequenceBpm(seq: Sequence): number | undefined {
        const opt = (seq as any).SequenceOptions as any;
        const bpmNode = opt?.bpm as any;
        const value = bpmNode?.value as number | undefined;
        return typeof value === 'number' ? value : undefined;
    }

    private getSequenceTimeSignature(seq: Sequence): TimeSig | undefined {
        const opt = (seq as any).SequenceOptions as any;
        const tsNode = opt?.timeSignature as any;
        const frac = tsNode?.fraction as string | undefined;
        if (!frac) return undefined;

        const m = /^([1-9]\d*)\/([1-9]\d*)$/.exec(frac.trim());
        if (!m) return undefined;

        const numerator = Number(m[1]);
        const denominator = Number(m[2]);
        if (!Number.isFinite(numerator) || !Number.isFinite(denominator)) return undefined;

        return { numerator, denominator };
    }


    private getTrackDefaults(track: Track): {
        defaultVelocity?: number;
        defaultDuration?: number; // beats
        defaultOctave?: number;
    } {
        const opt = (track as any).TrackOptions as any;
        const velocity = opt?.defaultVelocity?.value as number | undefined;
        const duration = opt?.defaultNoteDuration?.value as number | undefined;
        const octave = opt?.defaultOctave?.value as number | undefined;

        return {
            defaultVelocity: typeof velocity === 'number' ? velocity : undefined,
            defaultDuration: typeof duration === 'number' ? duration : undefined,
            defaultOctave: typeof octave === 'number' ? octave : undefined
        };
    }

    private isTuplet(x: any): x is Tuplet {
        return x && Array.isArray((x as any).events) && (x as any).tuple !== undefined;
    }

    private findRootSequence(node: any): Sequence | undefined {
        let cur: any = node;
        while (cur?.$container) {
            cur = cur.$container;
        }
        return cur as Sequence | undefined;
    }
}