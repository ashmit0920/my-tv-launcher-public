# Every change, commit by commit

The 88 commits made on top of [CleanYourTV](https://github.com/Gathin23/cleanyourtv) (from its commit `bd19f087`), oldest first. Each is one change, so that each can be undone alone. Start with [MY-TV.md](../MY-TV.md) for the whole picture.

```sh
git show <commit>      # exactly what it changed
git revert <commit>    # undo it, keeping everything else
```

"Later" says whether a newer commit changed the result: before you undo or copy an old commit, look there. Undoing one that was changed later can conflict; undo the later ones first, newest to oldest.

| # | Commit | Part | Title | What and why | Later |
|---|---|---|---|---|---|
| 1 | `58362dc9` | Dock | Dock: SmartTube, Netflix, Prime Video, Hotstar | Puts SmartTube, Netflix, Prime Video and JioHotstar first in `config.xml`'s dock list; the stock YouTube app leaves it. |  |
| 2 | `7b2811eb` | Dock | Live TV: use this TV's own app | `live_tv_package` names this TV's own live TV app. Another TV needs its own. |  |
| 3 | `2affcd2e` | Motion | Animations: calmer motion | Turns on `reduced_motion` and turns off `focus_overshoot`, as the TV's graphics chip is weak. |  |
| 4 | `9331ac1f` | Top bar | Top bar: round icons for Inputs, Wi-Fi and Settings | Inputs, Wi-Fi and Settings become round, icon-only buttons. |  |
| 5 | `c6a70037` | Top bar | Wi-Fi icon: green when online | The Wi-Fi icon is green only while connected (`wifi_status_color`). |  |
| 6 | `4d459457` | Top bar | Settings icon: green when online | Tried a green Settings icon while online. | Undone two commits later. |
| 7 | `9d2f87da` | Top bar | Top bar: Bluetooth button, green when Bluetooth audio is connected | New Bluetooth button, green while Bluetooth audio is connected. |  |
| 8 | `b4acbb89` | Top bar | Settings icon: back to white | Reverts the green Settings icon: green is only for Wi-Fi and Bluetooth. |  |
| 9 | `7da5d7aa` | Top bar | Bluetooth button: open Remotes and accessories | The Bluetooth button opens the TV's Remotes and Accessories page, or the Bluetooth audio app if that is refused. |  |
| 10 | `c4d533d9` | Top bar | Top bar order: Inputs, Wi-Fi, Bluetooth, Settings | Fixes the order: Inputs, Wi-Fi, Bluetooth, Settings. |  |
| 11 | `82d5e294` | Dock | Dock: clear glass | The dock becomes clear glass (`dock_glass`). |  |
| 12 | `166c19ba` | Wallpaper | Wallpaper: mountain and lake photos, changing every 30 minutes | Creates the theme `themes/my-tv` with eight free landscape photos, changing every 30 minutes. Sources are in its `CREDITS.md`. |  |
| 13 | `7afcfc3d` | Apps | Apps: Remove from Home, and an App library to add them back | Hold OK on an app to remove it from Home; the App Library adds it back. Nothing is uninstalled. |  |
| 14 | `402dd470` | Bottom row | Bottom row: Launcher settings, Play Store and Edit dock beside App library | Adds Launcher Settings, Play Store and Edit Dock beside App Library. | The Play Store button went later. |
| 15 | `f76cccb9` | Icons | Apps: 4 bigger icons per row | Four larger icons per row (`columns`). | Changed several times below; four is the final number. |
| 16 | `012591b4` | Bottom row | Bottom row: remove the Play Store button | Removes the Play Store button. |  |
| 17 | `e2cbf4ef` | Bottom row | Bottom row: round icons that open to show their name | The buttons are round icons that widen to show their name when focused. |  |
| 18 | `e0b4b352` | Bottom row | Names: App Library, Launcher Settings, Edit Dock in title case | Button names in title case. |  |
| 19 | `075d661f` | Dock | Dock: one scrolling row of all apps, with the buttons fixed below it | All apps in one row that scrolls sideways (`single_row`), with the bottom buttons fixed under it. |  |
| 20 | `65aeb55c` | Dock | Dock at the bottom; its three buttons appear on Down | Parks the dock at the bottom of the screen; its three buttons appear on Down. |  |
| 21 | `264e7761` | Icons | Icon shapes: tile_shape setting (wide, soft, pill, square, circle) | New theme key `tile_shape`: wide, soft, pill, square or circle. |  |
| 22 | `27dd4d60` | Icons | Icons: Slim, 6 per screen | Tried the slim shape with six per screen. | Replaced by the next commit. |
| 23 | `20036b66` | Icons | Icons: Slim shape, 5 per screen | Tried the slim shape with five per screen. | Replaced by "Icons: 4 per screen". |
| 24 | `85cf6a96` | Roasts | Greeting: no-mercy roast mode, polite one time in three | `roast_mode`: the greeting makes fun of whoever is watching. New file `Roast.java`. | The jokes later moved to the dock figure's bubble. |
| 25 | `8eb1b6de` | Secret code | Secret code: Up Up Down Down Left Right Left Right drops everything | A remote code makes every icon fall down, then come back. New file `SecretCode.java`. | The code itself changed later. |
| 26 | `0a38c614` | Icons | Icons: 4 per screen | Back to four wide icons per screen. | Final. |
| 27 | `03891a7c` | Roasts | Roasts easier to read; icons fall right off the screen | Longer reading time and larger words; in the secret code the icons fall right off the screen. |  |
| 28 | `d4bcc7f8` | Greeting | Greeting: a name of your own | Sets `greeting_name` in the theme. Put your own there. |  |
| 29 | `1deb96c7` | Header | Header: solid white text with a shadow, readable on bright skies | Solid white header text with a shadow, for bright photos (`header_white`). | The shadow was replaced two commits later. |
| 30 | `39088429` | Icons | Round icons: darker glass behind all seven | Darker glass behind the seven round buttons. | Lightened two commits later. |
| 31 | `2eaa33b6` | Header | Header: soft fade behind the text instead of shadows | A soft dark fade behind the header instead of text shadows, which looked dirty. |  |
| 32 | `8d627019` | Icons | Round icons: lighter glass | Lighter glass on the round buttons. | Final. |
| 33 | `4cc4f541` | Secret code | Secret code: Up Up Down Down Right Right Left Left; PM and the date fall too | The code becomes Up Up Down Down Right Right Left Left; AM/PM and the date fall too. | Final code. |
| 34 | `e4f31343` | Secret code | Secret code: the greeting falls too | The greeting falls too. |  |
| 35 | `6c7987bd` | Dock figure | Pataka: an original little gremlin sitting on the dock; he falls with the secret code | A small drawn figure sits on the dock (`dock_buddy`) and falls with the secret code. | Its picture was replaced by the next commit. |
| 36 | `35bf7786` | Focus | Liquid glass bubble that glides across the dock, the menu icons and the bottom buttons; figure from the owner's picture on the dock | `LiquidGlass.java`: the highlight stretches as it glides along the dock (`liquid_focus`). The dock figure becomes a picture, `drawable-xhdpi/dock_buddy.png`. | **Placeholder:** the picture here is a plain robot. |
| 37 | `857d14f1` | Dock figure | Dock figure: bigger | A larger picture. | Made smaller two commits later. |
| 38 | `88218c0e` | Focus | Bubble on the round icons: one clean ring, brighter glass, faster | One clean ring and a faster highlight on the round buttons. | Undone for the buttons two commits later. |
| 39 | `9f7bb69f` | Dock figure | Dock figure: 20 percent smaller | 20 percent smaller. | Final size. |
| 40 | `40468d45` | Focus | Round icons: back to their own ring and instant highlight; the bubble stays on the dock | Round buttons get their own ring and light up at once; the gliding highlight stays on the dock. |  |
| 41 | `39812135` | Continue Watching | Continue Watching: a row of picture cards under the dock | A row of picture cards under the dock, from what apps publish to Android TV's Watch Next list. Adds the `READ_TV_LISTINGS` and `INTERNET` permissions. |  |
| 42 | `dc92f572` | Continue Watching | Continue Watching: glass bubble, bigger thumbnails, smaller app icons | The glass highlight, larger pictures and smaller app icons on the cards. |  |
| 43 | `4b2dc61a` | Continue Watching | Continue Watching: the bubble follows the row when it scrolls | Fix: the highlight stayed behind when the row scrolled. |  |
| 44 | `7d9929e8` | Continue Watching | Continue Watching: every app that shares titles, each with a switch in Launcher Settings | Reads every app that shares titles, each with its own switch in Launcher Settings. New file `ContinueApps.java`. |  |
| 45 | `8a96789d` | Continue Watching | Two rows under the dock: Continue Watching (started titles only) and Suggested | Splits it in two: started titles in Continue Watching, all others in Suggested. |  |
| 46 | `b281c9f2` | Continue Watching | Continue Watching and Suggested: aligned with the dock's first tile | Fix: both rows start at the dock's first tile. |  |
| 47 | `b99d482f` | Dock | Up from the dock goes to the top icons again | Fix: Up from the dock reaches the top icons again. | Cards were added between them later. |
| 48 | `5a05c0c0` | Wi-Fi QR | Hold OK on Wi-Fi: show the network's QR code for guests | Hold OK on Wi-Fi to show guests a QR code. The picture `wifi-qr.png` lives only on the TV and git ignores it, as it holds the password. | **Placeholder:** `wifi_qr_name`. |
| 49 | `87f71c1a` | Header | Header: date as 30 December, 2026 with the week above it, today in green | The date as "30 December, 2026" with seven day circles above it, today in green. New file `WeekRow.java`. |  |
| 50 | `c4d9771f` | Wi-Fi QR | Wi-Fi QR: show the whole card, name and password included | Shows the whole picture, with its printed name and password. |  |
| 51 | `8497c855` | Header | Week circles: 20 percent smaller | Day circles 20 percent smaller. | Adjusted by the next commit. |
| 52 | `5104e0f2` | Header | Week circles: 10 percent bigger | Day circles 10 percent larger. | Final size. |
| 53 | `82df300a` | Wallpaper | Wallpaper: dark midnight gradient alongside the photos | Adds a dark midnight gradient beside the photos. | It is the starting picture now. |
| 54 | `0ee6c7a3` | Wallpaper | Wallpaper: full colour, so dark gradients show no rings | Fix: full colour (`wallpaper_true_color`), as the gradient showed rings. |  |
| 55 | `4c7f532a` | Settings | Launcher settings: keep choices made on the TV after a restart | Fix: choices made on the TV were lost at each start, because a line break in the saved theme revision made the theme look new. See `Config.revisionToken`. |  |
| 56 | `fae77a65` | Calendar | Calendar: the whole year and one month large, from a button in the bottom row | First calendar: a year and a month, drawn in `CalendarView.java`. | Redrawn since. |
| 57 | `c04f5b38` | Calendar | Calendar: frosted glass, holidays ringed, days to explore, in the Settings menu | Frosted glass, India's 2027 holidays (`Holidays.java`), and days to walk with the arrows. It moves to the Settings menu (hold OK on the gear). |  |
| 58 | `27859a5f` | Calendar | Calendar: a centred card over 60 percent of the screen | A centred card over 60 percent of the screen, not all of it. |  |
| 59 | `97078e58` | Calendar | Calendar: Home blurred around the card, a lighter blur through it | Home is blurred around the card, with a lighter blur seen through it. | The see-through part is nearly gone in the last redesign. |
| 60 | `3233a112` | Calendar | Calendar: opens on the current month with today picked | Opens on today, not on January 2027. |  |
| 61 | `d4b7a696` | Calendar | Calendar: darker card and darker Home behind it | A darker card, and a darker Home behind it. |  |
| 62 | `61b188b2` | Roasts | Roasts: said by the dock's buddy in a bubble that comes and goes; the greeting stays polite | The dock figure says the jokes in a speech bubble that comes and goes every 10 minutes; the greeting is polite again. |  |
| 63 | `a90554e9` | Roasts | Speech bubble: level with the buddy's face | The bubble sits level with the figure's face. |  |
| 64 | `b475a775` | Weather | Weather: a glass strip over the dock, fetched morning and evening; the gradient stays when the theme changes | A glass strip with the weather from Open-Meteo (no key needed). New files `Weather.java` and `WeatherStrip.java`. `wallpaper_start` picks the first wallpaper. | **Placeholder:** `weather_city`, `weather_latitude`, `weather_longitude`. |
| 65 | `9e895aad` | Roasts | Speech bubble: stays 24 seconds | The bubble stays 24 seconds, three times longer. |  |
| 66 | `a67a1ba0` | Weather | Weather: fetched at 11 in the morning and 6 in the evening | Fetched only at 11:00 and 18:00, and kept in between. |  |
| 67 | `774da5aa` | Home cards | Home cards: the weather, a film and series roulette, and the next holiday over the dock | Three cards over the dock: weather, a film and series picker, and the next holiday (`home_cards`). New file `HomeCards.java`. |  |
| 68 | `124f2eca` | Home cards | Home cards: OK opens the weather to the whole strip and the row scrolls; Surprise Me picks from every streaming app, with a mood | OK opens the weather to a full strip. The picker becomes "Surprise Me": a random title from any installed streaming app, with a one-word mood. New files `Picks.java` and `assets/picks.json`. | **Placeholder:** the titles in `picks.json`. |
| 69 | `2fb63dcf` | Home cards | Weather card: opens at the cards' own height, and turns small again on going to the next card | The open strip has the cards' height, and turns small again on moving to the next card. |  |
| 70 | `4fed12ce` | Header | App name: starts at the first tile's edge | Fix: the app's name starts exactly at the first tile's edge. |  |
| 71 | `f57b347f` | Home cards | Home cards: a colour of glass for each | Coloured glass: blue weather, pink Surprise Me, orange holiday. |  |
| 72 | `48f4d1e2` | Home cards | Home cards: the focused card glows in its own colour, without the white glass over it | The focused card glows in its own colour. The white highlight washed the colours out. |  |
| 73 | `98e4d360` | Home cards | Weather card: the highlight keeps its left side still and opens and closes from the right, in step with the card | Fix: the highlight's left side stays still while the weather opens and closes. | It lost the highlight on moving right; the next commit fixes that. |
| 74 | `1486a079` | Home cards | Home cards: the highlight rides on its card while the weather closes, instead of vanishing on the way right | Fix: the highlight is placed on its card at every frame, without springs. |  |
| 75 | `4969424e` | Roasts | Roasts: ten times as many, dealt from a shuffled deck | From 31 jokes to 301, dealt like a shuffled deck: none repeats until all have been seen. |  |
| 76 | `f620b598` | Roasts | Roasts: twice as many again, 120 for each part of the day | 601 jokes: 120 for each of five parts of the day, and one for Mondays. |  |
| 77 | `a332c485` | Calendar | Calendar: the picked day large beside its month, and a cleaner whole year; Sundays white like the rest | Redesign: the picked day large on a coloured panel (green today, orange holiday, blue otherwise) beside its month, and a cleaner year. Sundays are no longer red. |  |
| 78 | `ce8b7db3` | Birthdays | Birthdays: friends' days from a private file, pink in the calendar | Friends' birthdays from `birthdays.txt` beside `config.json` on the TV, every year, pink in the calendar. New file `Birthdays.java`. Git ignores the real list. | **Placeholder:** `themes/my-tv/birthdays.example.txt`. |
| 79 | `adc07c45` | Home cards | Home cards: a decorated birthday card in place of the holiday from five days before | From five days before a birthday until the day itself, the holiday card becomes a violet birthday card with confetti and emoji (`HomeCards.decorate`). | The next commit makes the decorations grow. |
| 80 | `395bff70` | Home cards | Birthday card: more decorations each day, from none at five days to a full party on the day | The decorations grow by the day: none at five days, a balloon at four, the cake at two, presents at one, and a full party on the day. |  |
| 81 | `70bd88f4` | Settings menu | Settings menu: memory and storage in use, opening the TV's list of apps | Memory and storage in use, as two rows; OK on either opens the TV's list of apps, where they can be freed. |  |
| 82 | `ef31b8b5` | Wallpaper | Wallpaper button: a page of photos, each with Home on it as the TV would show it | A Wallpaper button under the dock. Its page shows every picture with one small, shared copy of Home over it, so it costs little memory. New file `WallpaperPicker.java`. |  |
| 83 | `a1a315a9` | Settings menu | Settings menu: memory and storage open the TV's Daily Manage app | Memory and storage open the TV's own Daily Manage app, or the list of apps on a TV without it. |  |
| 84 | `c42c4125` | Wallpaper | Wallpaper button: the live preview, Home in a small frame wearing the focused picture | The page of photos becomes a live preview: the real Home shrinks into a frame and wears the focused picture. About 13 MB more memory at most. |  |
| 85 | `c12a8f42` | Weather | Weather card: a moving sky, India's air quality index and what it feels like; opened, one useful line, a curve and tomorrow | The weather card gets a sky that moves with the weather, India's air quality index and what it feels like. Opened: one useful line, a temperature curve and tomorrow. New files `Air.java` and `WeatherSky.java`. |  |
| 86 | `d2b7f66c` | Surprise Me | Surprise Me: OK spins again, holding OK plays the pick | OK spins again and holding OK plays the pick; it was the other way round. |  |
| 87 | `72c945d5` | Weather | Weather card: PM2.5 and PM10 when it is open | PM2.5 and PM10 for this hour in the opened card, each with the colour of its own scale. |  |
| 88 | `a841317f` | Wallpaper | Wallpaper: seven dark night photos | Seven dark night photos after the midnight gradient, to balance the light ones: lakes, northern lights, the Milky Way and Yosemite. Captions and credits included. |  |
