# APD V6 — Walking City / Ходячий город

Original replacement composition. The previous lost score was not available; this is new music, not an approximation of its notes. Scope: the exploration theme for floors 26–29 only. No boss or Paradise City music.

## Composition
D minor, 84 BPM, 3/4, 32 bars (68.571429 seconds), 5 parts, 419 note attacks. A restrained clockwork waltz: tango accordion, celesta, slow strings, pizzicato bass, side stick and closed hi-hat. Bars 1–8 introduce the motif, 9–16 develop it, 17–24 thin the texture, and 25–32 return to the theme with a dominant cadence into bar 1. The musical choices are new, not previously approved specifications.

## Files
- `core/src/main/assets/music/apd_walking_city.ogg` — game resource, Vorbis stereo, 44.1 kHz.
- `score.matrix.txt` — manually written note matrix. Each part has 32 rows and 6 eighth-note cells per row. `~` extends the previous note/chord, `.` is rest, `+` joins simultaneous pitches. C4 is middle C. C#2/F#2 in the percussion part mean GM drum keys 37/42.
- `apd_walking_city.mid` — editable Standard MIDI file; tempo, time signature, key, instrument assignments and note events.
- `apd_walking_city.mp3` — listening preview, not intended for gapless in-game looping.
- `render_music.py` — offline source renderer; never invoked by the game.

## Re-render
Python 3 with `numpy` and `mido`, FluidSynth 3 shared library, GM soundfont and ffmpeg with Vorbis/MP3 encoders. Run `python render_music.py --soundfont /path/to/TimGM6mb.sf2 --output /path/to/output` from any directory. On another OS set `APD_FLUIDSYNTH` to the shared library filename or absolute path. Copy the newly rendered OGG into the game music directory.

## Verification
- All five matrices parsed: 32 bars of six cells; 419 note events. MIDI has six tracks including metadata; each ends at tick 46080, duration 68.571456 seconds.
- OGG decoded successfully to 3,024,000 stereo frames at 44,100 Hz. Decoded peak 0.544467 FS, RMS 0.095235, maximum first/last sample difference 0.000577 FS. No digital clipping; seam conditioned by 4 ms envelopes. MP3 decoded successfully.
- No listening test or live game playback performed. Numerical seam checks do not prove perceptual seamlessness.
- Resource-only patch for Recovery 02; no Java code, existing music, saves, or gameplay altered. Walking City does not exist in Recovery 02 and its music is not registered yet. Call the existing Music API with `music/apd_walking_city.ogg` and looping enabled when implementing WalkingCityLevel. No Gradle build required for this resource-only patch.

## Credits
Original note sequence and arrangement created for APD. Rendered using TimGM6mb (Tim Brechbill, David Bolton; distributed under GPL-2). Soundfont is not bundled. See `SOUNDFONT_CREDITS.txt` for upstream source and attribution. No existing SPD melodies or audio tracks used.
