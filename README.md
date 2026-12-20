![Time Nudge: simple time nudges for a more focused day](assets/banner.png)

A countdown for people who lose track of time. Tell it how long you have, and it keeps you honest: it
speaks up as time runs out, sounds an alarm at zero and keeps reminding you when you run over. It also
tracks how long things really take compared to what you planned.

**No internet permission, no ads, no tracking.** Everything stays on your phone. Works on Android 7.1
and later; it was built for an old phone that stays at home.

**Download:** the APK is attached to each [release](https://github.com/nikossvnk/time-nudge/releases/latest).

## What it does
- Enter minutes (or tap 5/10/15/20/30), tap a preset, or pick **Until a time…**.
- Full-screen countdown with a shrinking wedge that turns from yellow to orange to red. Screen stays
  on while the timer runs; once it's over, the screen turns off and the phone locks as usual.
- Spoken alerts at least every 5 minutes, denser toward the end, with more beeps and louder volume
  each time. For 10 minutes: 3, 6, 8, 9 and 9.5 minutes in, then the alarm at 10. Timers over
  15 minutes announce every 5 minutes left, then 2 min, 1 min and 30 s.
- At zero: "Time's up!" and a looping alarm. Past zero it keeps counting (+1:30) and says
  "N minutes over" every minute up to 10, then every 5 minutes. The alarm sound stops by itself
  after 2 minutes over, and the run auto-closes after 30 (logged with a "?").
- The notification shows the time left (or over), the end time and a **Done** button.
- If Android kills the app mid-run, the timer comes back where it was (it's saved, and an alarm
  wakes it for the next announcement), and your alarm volume is still restored at the end.
- Tap **Done ✓** when you finish: it logs planned vs actual time. The home screen shows your
  track record, e.g. "You usually need about 1.4× the time you plan". Runs that auto-ended
  (nobody tapped Done) are listed with a "?" but left out of the averages.
- Presets show how long they usually take you (median of the last 10 runs, after 3). Long-press
  one to switch it to that time; swipe one left to delete it (Undo shows for 8 seconds).
- History shows the last 5 runs by day; **Show all** lists everything kept (the last 100).
- **Settings** (the gear on the home screen) can turn off the voice, vibration, rising volume or
  overtime reminders, and change the alarm sound, how long it rings (1–10 min), when an unattended
  run ends (10–120 min over) and the quick-pick buttons. The numbers above are the defaults.
- Light and dark themes: follows the phone's dark theme setting, or pick Light or Dark in
  **Settings**. On Android 12+ the app takes its colors from the phone's palette (Material You),
  unless **Dynamic colors** is off. The countdown's yellow, orange and red never change.

## Build
No Gradle needed. On Ubuntu (24.04 or 26.04):

```sh
sudo apt install aapt apksigner dalvik-exchange zipalign default-jdk-headless curl unzip
./build.sh            # → build/TimeNudge.apk
```

The app targets Android 17 and runs on Android 7.1 and later. On first run `build.sh` downloads two
platform `android.jar` files from Google's SDK repository into `platforms/` and checks their
SHA-256: Android 17 (API 37) to compile against, and Android 14 (API 34) for the resources, the
newest that Ubuntu's `aapt` can read.

`build.sh` signs with `keystore/timenudge.jks` (gitignored), or with `KEYSTORE=/path/to/key.jks`, using
the password in `KEYSTORE_PASSWORD`, and stops if either is missing. Keep the key: updates signed with
the same key install over the old version without losing presets and history. To create one the first
time (keytool asks for the password):

```sh
mkdir -p keystore && keytool -genkeypair -keystore keystore/timenudge.jks \
  -alias timenudge -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Time Nudge"
```

GitHub Actions builds `TimeNudge-<version>.apk` on every push (download it from the run's artifacts) and attaches it to
a release when you push a `v*` tag. It signs with the repository secrets `KEYSTORE_BASE64`
(`base64 -w0 timenudge.jks | gh secret set KEYSTORE_BASE64`) and `KEYSTORE_PASSWORD`.

## Test
`test/` holds Robolectric tests (Maven + JDK 21) that run each timer scenario in simulated time, once
on Android 7.1 and once on Android 17: `./build.sh` first (for the platform jars), then
`cd test && mvn test`. Robolectric's Android 17 runtime needs x86-64 Linux (or macOS).

## License
GPL-3.0-or-later. See [LICENSE](LICENSE).
