# AURA OS — Technical Architecture v1.0

## Product definition
AURA is a custom, device-first household AI smart display. Confirmed direction: custom form factor, 10-inch landscape touchscreen, Android/AOSP foundation and hybrid offline/online operation.

## Layers
1. AURA Experience: Home, Talk, Study, Focus, Music and Connect.
2. AURA OS Shell: launcher, navigation, settings, notifications, profiles and accessibility.
3. AURA System Services: audio, display, networking, power and privacy controls.
4. AURA Intelligence: provider router, conversations, voice, approved memory, study engine and connectors.
5. Android Platform: AOSP framework, ART, HAL, Linux kernel and device-specific drivers.
6. Hardware: ARM64 SoC, display, touch controller, audio, wireless, power and physical microphone mute.

## Current implementation boundary
The native Kotlin/Compose app is a UI prototype. It is not a replacement Android launcher, privileged system service, AOSP product build or bootable OS image. The prototype online indicator is a local demo toggle. Talk does not call an AI provider. Focus is a local timer.

## Confirmed device requirements
- Custom smart-display form factor
- 10-inch landscape touchscreen
- Touch and voice interaction target
- Hybrid offline/online behaviour
- Wi-Fi and Bluetooth
- Integrated speaker and microphone
- USB-C charging
- Physical microphone mute
- No camera by default

Hardware targets such as 4–8 GB RAM and 64 GB storage remain provisional pending board and workload selection.

## Security principles
- Separate member data and sessions.
- Keep provider credentials server-side.
- Use encrypted network transport.
- Make history and memory user-controlled.
- Do not expose one member's private data to another.
- A physical microphone mute must disable microphone capture in hardware or through a verified trusted control path.
- Never represent UI toggles as actual security controls.

## Next engineering gates
1. Compile and test the native interface.
2. Define profile and local-data models.
3. Select an AOSP-supported development target after compatibility research.
4. Establish an AOSP build environment.
5. Implement and test the system shell and hardware integration.
