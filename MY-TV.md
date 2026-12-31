# My TV launcher

A personal Android TV / Google TV home screen, built on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin
(MIT licence, see [LICENSE](LICENSE)). This file explains what was added. **Every single commit is explained in
[docs/my-tv-commits.md](docs/my-tv-commits.md).** Everything else in this repository is the original project's.

Made for a Skyworth/Croma Google TV (Android 14, 1920 x 1080). It is **not** the TV's default Home: Google TV stays
the default and this launcher is opened from a button on the remote.

## What it does

| Part | How it works on the remote |
|---|---|
| Dock | One scrolling row of apps, four on the screen. Hold OK on an app to remove it from Home. Down goes to Continue Watching, Suggested, and then App Library, Arrange Apps, Wallpaper and Launcher Settings. |
| Cards over the dock | Weather with the air quality (OK opens the full strip, OK again closes it), Surprise Me (OK picks a title and OK again plays it, hold OK to pick another; none comes twice before all have come), Next Holiday (OK opens the calendar), which turns into a birthday card five days before a friend's birthday. |
| Tonight | From 8 PM the middle card is what was left half watched, with its end time. OK plays it, holding OK is Surprise Me. |
| Sun and moon | OK swaps the day and night wallpaper. Hold OK for the sleep timer (30, 60 or 90 minutes) and the times of day and night. |
| Calendar | Also in the Settings menu: hold OK on the gear. Arrows pick a day, OK switches between the day and the year. Birthdays, events and reminders are added and changed there. |
| Settings menu | Hold OK on the gear: the calendar, memory and storage in use, and the launcher's own settings. |
| Dock figure | Tells a joke in a bubble for 24 seconds, every 10 minutes; Launcher Settings changes how often. Your own jokes: hold OK on the gear. |
| Wi-Fi | Hold OK on the icon for the guests' QR code. |
| Secret code | Up Up Down Down Right Right Left Left. |

## The short way: a new computer and a new TV

Clone this repository, open the folder in Claude Code or another coding agent, and say: *"Read MY-TV.md and set this
up on my TV."* Have ready: the TV and the computer on the same Wi-Fi, Developer options and Wireless debugging turned
on, the pairing code and address the TV shows, and your own details for the placeholders below. By hand:

## Set it up on a new computer

You need git, a full JDK from 17 to 22, and the Android SDK (platform 34, build-tools 34.x, platform-tools).

```sh
git clone <this repository>
cd <its folder>/launcher
echo "sdk.dir=/path/to/Android/Sdk" > local.properties    # forward slashes, on Windows too
sh ./gradlew testReleaseUnitTest assembleRelease           # on Windows run it in Git Bash
```

The app is then `launcher/app/build/outputs/apk/release/app-release.apk`. Turn on Developer options and Wireless
debugging on the TV, pair with `adb pair`, and:

```sh
adb connect TV_ADDRESS:PORT
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell pm grant com.gathin.tvhome android.permission.READ_TV_LISTINGS     # Continue Watching and Suggested
adb shell pm grant com.gathin.tvhome android.permission.WRITE_SECURE_SETTINGS # only for the sleep timer
adb shell am start -n com.gathin.tvhome/.MainActivity                        # the first start makes its folder
adb push ../themes/my-tv/config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
adb push ../themes/my-tv/wallpapers /sdcard/Android/data/com.gathin.tvhome/files/
adb shell am force-stop com.gathin.tvhome
```

In Git Bash on Windows, first run `export MSYS_NO_PATHCONV=1`, or it rewrites the `/sdcard` paths. If the TV refuses a
push into that folder, push to `/data/local/tmp` and copy it from there with `adb shell cp`.

The app is signed with the computer's own debug key. **A build from another computer cannot update an installed one**:
uninstall the launcher first, which also deletes its theme and settings on the TV.

`WRITE_SECURE_SETTINGS` is a strong permission: with it the launcher can change protected settings. The sleep timer uses it
to switch its own accessibility service on for a timer and off again. Leave the line out if you do not want the timer.

## Placeholders to fill in

Private details and material that is not free to share were taken out of every commit, not only the newest.

| Where | What to put there |
|---|---|
| `themes/my-tv/config.json`: `greeting_name` | The name in the greeting |
| same: `weather_city`, `weather_latitude`, `weather_longitude` | Your city; two decimals are enough. 0 and 0 is a place in the ocean. |
| same: `wifi_qr_name` | Your Wi-Fi's name, exactly |
| `wifi-qr.png`, beside `config.json` on the TV | A picture of your Wi-Fi QR code. It holds the password: never commit it (git ignores it). |
| `birthdays.txt`, beside `config.json` on the TV | Your friends' birthdays, as in `themes/my-tv/birthdays.example.txt`. Private: git ignores it. |
| `launcher/app/src/main/res/drawable-xhdpi/dock_buddy.png` | Your own figure: a transparent PNG about 70 x 147, sitting |
| `launcher/app/src/main/res/drawable-nodpi/banner_jiohotstar.png` | A tile picture, 720 x 405, for that app |
| `launcher/app/src/main/assets/picks.json` | Your own titles, in the format of the examples. `app` is the package name of an installed streaming app, `url` a link which that app opens. |
| `launcher/app/src/main/res/values/config.xml`: `live_tv_package` and the dock list | Your TV's own apps (`adb shell pm list packages`) |

## Where the code is

All in `launcher/app/src/main/java/com/gathin/tvhome/`, plain Java without a UI framework.

| File | What it holds |
|---|---|
| `MainActivity.java` | The home screen: focus, the gliding highlight, rows, menus, the speech bubble's timing |
| `Config.java` | Reads `config.json`; each key has a comment |
| `HomeCards.java`, `Picks.java`, `Deck.java` | The three cards, the titles, and their shuffled order |
| `WeatherStrip.java`, `Weather.java`, `Air.java`, `WeatherSky.java` | The weather's download and drawing, its hours, the air quality index, and the moving sky |
| `CalendarView.java`, `Holidays.java`, `Birthdays.java` | The calendar, the birthdays, and the holidays of 2026 to 2030. **Later years need a new list.** |
| `HolidayArt.java` | What the third card wears on a holiday |
| `DayNight.java`, `SleepTimer.java`, `Tonight.java`, `Place.java` | Day and night pictures, the sleep timer, the evening card, and the search for a city |
| `Roast.java`, `DockDecoration.java` | The jokes (at most 44 letters each), and the dock's glass, figure and bubble |
| `ContinueRow.java`, `ContinueApps.java`, `WatchNext*.java`, `Thumbs.java`, `WatchLaunch.java` | Continue Watching and Suggested |
| `GlassView.java`, `LiquidGlass.java` | The highlight and its stretch |
| `WallpaperPicker.java`, `WallpaperPlayer.java` | The Wallpaper page, and the picture behind Home |
| `WeekRow.java`, `SecretCode.java` | The day circles, and the secret code |

Theme keys added here: `tile_shape`, `liquid_focus`, `continue_row`, `wifi_qr_name`, `weather_city`, `weather_latitude`,
`weather_longitude`, `home_cards`, `dock_buddy`, `roast_mode`, `wallpaper_start`.

## Worth knowing before a change

- Pushing a **changed** `config.json` makes the launcher drop the choices made in Launcher Settings on the TV. That is
  the original project's design. `wallpaper_start` brings the wallpaper back.
- The highlight normally moves with springs. While a card changes size it must be placed directly
  (`MainActivity.glassWithCard`), or it trails behind the card's edges.
- Holidays marked `*` in `Holidays.java` depend on the moon and may move by a day.
- The weather and the air come from Open-Meteo, which is sent only the two coordinates. The air is a model's estimate on
  squares of about 45 km, not a station's reading.
- When testing with `adb shell input keyevent`, check what has the focus before each OK: it can start a film or switch
  the TV's input. Do not send keys while somebody is watching.
- Make one commit for one change, run the tests, and add its row to `docs/my-tv-commits.md`.
