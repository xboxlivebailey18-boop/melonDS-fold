# melonDS Fold Edition — prototype 01

Unofficial GPL-3.0 fork of [melonDS Android](https://github.com/rafaelvcaetano/melonDS-android).
The existing emulator core is unchanged.

## First build
- Separate install package: `me.magnum.melonds.fold.dev` (debug).
- The default layout uses the horizontal crease when Android reports one.
- A large, nearly square flat display is treated as two halves if no crease is reported.
- Top screen fills the upper region at its original 4:3 ratio; lower touch display is centered between the D-pad and face buttons. Shoulder buttons and a utility row remain outside the touch display.
- The outer screen and vertical-fold book posture use existing layouts. Custom user layouts keep priority.
- The PlayStore-flavor debug build is intentionally used to avoid the upstream GitHub auto-updater; it is not published to Google Play.

## Phone testing
1. In the repository Actions tab, enable workflows if prompted and choose Fold Edition test APK, then Run workflow (master).
2. Once green, open the run, download the melonDS-Fold-test artifact ZIP, and extract the APK.
3. Install it beside the original emulator. Use a separate ROM/save directory or back up saves before testing; both apps can access a shared directory if granted.
4. Launch a game using the default layout, rotate the unfolded phone so the crease is horizontal, then try the half-open posture and cover display. Try holding a direction and pressing a face button together, touchscreen corners, L/R, Start/Select, and the utility controls.
5. Report screenshots and any input or layout issues.

The first test build is signed with the runner's debug key. A later runner may use a different key; Android will reject a direct update in that case. Establish a persistent signing key before regular releases; do not uninstall without exporting saves.

## Next iteration
Custom console skin, configurable haptics, per-posture settings, and persistent signing. Fold behavior and geometry are not verified on physical hardware until tested.
