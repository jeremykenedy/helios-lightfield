# Architecture

Helios Lightfield is a native Android application with a DreamService, settings activity, preview activity and settings provider. An OpenGL ES 2.0 surface renders continuously from elapsed session time. Media decoding and network access are unnecessary.

A static strip contains 256 segments. A vertex shader bends each strip into the chosen sculpture, projects it through a moving camera and sets depth shading. Two additive passes draw a soft glow and luminous core. The fragment shader shades the strips. A separate quad supplies the dark or atmospheric background. The previous whole frame strand shader has been removed.

A timer requests frames at the selected target rate. OpenGL work stays on the GL thread. Pausing the preview or dream stops the timer and suspends the surface. Resuming continues without including time spent paused. Shader setup and preference reads happen once per scene. Quality bounds the surface long edge independently of strand count.

LightOptions and LightControls resolve persisted choices and random selections into bounded renderer values. SettingsValues validates provider updates. These classes and LightGeometry are pure Java and covered by the host line and branch gate. Native lifecycle, shader execution and rendered pixels require the checks documented in [verification](VERIFICATION.md).

The Python installer fetches this repository's signed release and checksum after a user starts it. It verifies HTTPS URLs, trusted redirects, file size and SHA-256 before invoking ADB. It preserves system screensaver selection and power settings.
