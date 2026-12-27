# Configuration

Open Helios Lightfield from the TV launcher or device screensaver settings. The remote-friendly settings page includes a full-screen preview. Values persist locally and apply the next time a screensaver session starts.

| Setting | Default | Choices |
|---|---|---|
| Motion speed | Slow | Slow, Medium, Fast, Random |
| Light strands | Balanced | Few, Balanced, Many, Random |
| Glow intensity | Luminous | Soft, Luminous, Intense, Random |
| Color palette | Solar amber | Solar amber, Polar blue, Emerald, Rose gold, Spectrum, Random |
| Light sculpture | Orbital | Orbital, Ribbons, Helix, Flower |
| Ribbon thickness | Medium | Hairline, Thin, Medium, Broad |
| Sculpture scale | Balanced | Intimate, Balanced, Wide |
| Ribbon twist | Flowing | Gentle, Flowing, Intricate |
| Camera movement | Orbit | Still, Orbit, Wandering |
| Background | Midnight | Black, Midnight, Nebula |
| Render resolution | HD | Balanced (1280), HD (1920), Native (up to 3840) |
| Frame rate | 60 | 15, 24, 30, 60 |
| Motion direction | Forward | Forward, Reverse |
| Randomize all settings each start | Off | Off, On |

Each setting supports Random independently. Enabling global randomization selects the scene settings again when the DreamService starts. Changes apply on the next screensaver session.

The app's settings provider exposes its schema and current values at:

- `content://com.jeremykenedy.helioslightfield.settings/schema`
- `content://com.jeremykenedy.helioslightfield.settings/settings`

The schema cursor has `key`, `title`, `type`, `default`, `choices`, and `randomAllowed` columns. The settings cursor has `key` and `value`. To update one value, call `ContentResolver.update()` on `/settings` with `ContentValues` containing `key` and `value`. The provider rejects unknown keys and values. `randomize_all` uses a boolean string; other settings use strings from the listed choices.

Fire TV UI can open these settings and read the provider schema. All controls are local to this screensaver.

The scene uses perspective ribbon meshes with a luminous core and a separate glow layer. Resolution is independent of strand count. Select Balanced or a lower frame rate if your TV needs less GPU work. Frame rate choices are targets. Measure on the intended TV before treating them as sustained rates.

Native follows the display up to 3840 pixels on the long edge. HD caps that edge at 1920 and Balanced at 1280. All added controls support Random. Existing speed, density, glow and palette preferences stay saved during upgrades.
