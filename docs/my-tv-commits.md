# Every change, commit by commit

The 156 commits made on top of [CleanYourTV](https://github.com/Gathin23/cleanyourtv) (from its commit `bd19f087`), oldest first. Each is one change, so that each can be undone alone. Start with [MY-TV.md](../MY-TV.md) for the whole picture.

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
| 89 | `3b2fd3654` | Top bar | HDMI button: holding OK opens the same list | Holding OK on the HDMI button opens the same list as OK. |  |
| 90 | `a89983378` | Top bar | Bluetooth button: holding OK opens the pairing page | Holding OK on the Bluetooth button opens the pairing page. | Changed four commits later: it opens Remotes and Accessories. |
| 91 | `d4fb54bb2` | Settings menu | Settings menu: Edit Dock and Reorder Apps are one, Arrange Apps | Edit Dock and Reorder Apps did nearly the same, so they became one: Arrange Apps. |  |
| 92 | `9382169b7` | Settings menu | Settings menu: Module Cards only when there are some | Module Cards shows only when a module card exists. |  |
| 93 | `a7dc7ba96` | Jokes | Deadpool: a few office jokes | A few office jokes. |  |
| 94 | `0bc8ee1e0` | Top bar | Bluetooth button: OK opens the Bluetooth app, holding it Remotes and accessories | OK opens the TV's Bluetooth app; holding it opens Remotes and Accessories. |  |
| 95 | `f7003a427` | App icon | App icon and banner: a bright house instead of the dark waves | A bright house as the app's icon and banner, so that it is easy to find in lists. |  |
| 96 | `a89568246` | Jokes | Joke test counts the two new morning ones | The test expects the two new morning jokes. |  |
| 97 | `09c63936e` | Day and night | Wallpaper: a day and a night picture, changing at 6:30 or any other time | A day and a night wallpaper, changing at 6:30 or any other time. New file `DayNight.java`. | Random pictures came later. |
| 98 | `351422a38` | Cards | Stronger glass on bright wallpapers: by itself, always or off | Stronger glass on bright wallpapers: by itself, always or off. New file `GlassTint.java`. | Replaced by "Cards: solid colours that stay readable". |
| 99 | `fc6cab178` | Calendar | Calendar: birthdays, holidays and events of your own with the remote | Add birthdays, holidays and events with the remote. They are kept beside `config.json` on the TV, not in this repository. |  |
| 100 | `ab7df0eec` | Holiday card | Holiday card dressed for the holiday: some the day before, more on the day | The card is dressed for the holiday: a little the day before, more on the day. New file `HolidayArt.java`. | Redrawn several times below. |
| 101 | `3cbec7e46` | Calendar | Calendar: download or delete the holidays of 2026, 2028, 2029 and 2030 | Tried downloading and deleting the holidays of other years. | Undone three commits later. |
| 102 | `4dcad39b6` | Holiday card | Holiday pictures without square backgrounds | The pictures lose their square backgrounds. |  |
| 103 | `11ebd0380` | Holiday card | Holiday card: a thin line drawing and gold dust instead of emoji, 30 and 60 percent | Thin line drawings and gold dust instead of emoji, at 30 and 60 percent. |  |
| 104 | `fc9e4f2bb` | Calendar | Revert "Calendar: download or delete the holidays of 2026, 2028, 2029 and 2030" | Reverts the download and delete option; the years are built in instead. |  |
| 105 | `e9862f5af` | Calendar | Calendar: the holidays of 2026 to 2030 built in, and Valentine week | The holidays of 2026 to 2030 are built in, and Valentine week. |  |
| 106 | `d824bc8a2` | Holiday card | Holiday card: one good emoji for the day, a diya, a kite, a rose, and its own words | One emoji that belongs to the day (a diya, a kite, a rose) and the day's own words. |  |
| 107 | `fa93410ab` | Jokes | Deadpool: thirty more office jokes | Thirty more office jokes. |  |
| 108 | `678fc2093` | Holiday card | Holika Dahan does not say Happy Lohri | Holika Dahan no longer says Happy Lohri. |  |
| 109 | `c62fcf8e9` | Holiday card | Holiday card: a few emoji that belong to the day | A few emoji that belong to the day instead of one. |  |
| 110 | `f644a1a60` | Jokes | Deadpool: Punjabi and Thapar jokes | Punjabi and Thapar university jokes. |  |
| 111 | `e6c001eaa` | Dock | JioHotstar tile: the round Jio logo and Hotstar on white | An own tile for JioHotstar. In this repository the picture is a placeholder. |  |
| 112 | `e8ec84b1c` | Jokes | Deadpool: the Thapar jokes are for graduates | The Thapar jokes are for graduates. |  |
| 113 | `289d2285b` | Jokes | Deadpool: jokes of your own with the remote | Add and remove jokes of your own with the remote; one joke in four is one of them. |  |
| 114 | `06a0ecd8a` | Dock | JioHotstar tile: Hotstar in Poppins Bold | Another font on the JioHotstar tile (a placeholder here). |  |
| 115 | `f84dd1323` | Keyboard | Keyboard comes back for a second question | The TV's keyboard comes back for a second question. | Finished two commits later. |
| 116 | `16882b729` | Calendar | Calendar: change the name or date of what is there | Change the name or date of an event that is already there. |  |
| 117 | `49beae05c` | Keyboard | Keyboard: put away before the next question, so it comes back | It is put away properly before the next question, which had kept it from coming back. |  |
| 118 | `8e9fd10ce` | Calendar | Calendar: Reminder is always among the tags | Reminder is always among the tags. |  |
| 119 | `c08ffe001` | Holiday card | Reminder card: hold OK to mark it done or change its date | Hold OK on a reminder to mark it done or change its date. |  |
| 120 | `d3bc3d7a8` | Launcher Settings | Launcher Settings: a glass panel over Home, like the other menus | The page is a glass panel over Home, like the other menus. |  |
| 121 | `3cb24ee26` | Dock | JioHotstar tile: hotstar in small letters, Raleway | The final font of the JioHotstar tile (a placeholder here). |  |
| 122 | `c0e6e7a0a` | Day and night | Top bar: a sun and moon button for the day and night picture | A sun and moon button in the top bar: OK swaps the picture, holding OK opens its settings. |  |
| 123 | `e48d5e2fa` | Bottom row | Bottom row: Arrange Apps is back | Arrange Apps is back in the bottom row. |  |
| 124 | `6c8135863` | Top bar | Top bar: day and night first, apart, and the arrows go round | Day and night comes first, a little apart, and the arrows go round at both ends. |  |
| 125 | `9a0c1866d` | Day and night | Day and night: a random picture at every change | A random picture at every change, never the same twice in a row. |  |
| 126 | `3ba52febf` | Day and night | Sun and moon button: shows the kind of picture in use | The icon follows the picture in use, not the clock. |  |
| 127 | `4f1b60ec9` | Top bar | Top bar: all icons in one glass capsule, with a line after day and night | All icons in one glass capsule, with a thin line after day and night. |  |
| 128 | `16c967248` | Cards | Cards: solid colours that stay readable on bright pictures, or glass | Solid colours that stay readable on bright pictures; Launcher Settings can bring the glass back. |  |
| 129 | `24b7f1c97` | Cards | Solid cards: nothing of the picture shows through | Solid cards are really solid: a leftover transparency let the picture through. |  |
| 130 | `4a627fe0d` | Dock figure | Dock: Deadpool sits in front of the focus ring | The figure sits in front of the focus ring. |  |
| 131 | `f049eafbf` | Dock | Dock: the same light glass on every picture | The same light glass on every picture. |  |
| 132 | `1710c505a` | Launcher Settings | Launcher Settings: a shorter hint for Cards | A shorter hint for Cards, as the old one was cut off. |  |
| 133 | `b2241d9e6` | Day and night | Day and night: Garibaldi Lake is a night picture | Garibaldi Lake counts as a night picture. |  |
| 134 | `7371e0bc4` | Top bar | Top bar: the capsule has the same glass as the dock | The capsule has the same glass as the dock. |  |
| 135 | `ff1582d0d` | Cards | Home cards: a little smaller | The three cards are ten percent smaller. | Bigger again below. |
| 136 | `dfe7fd700` | Show rows | Show rows: four bigger tiles across the whole width | Exactly four larger tiles across the dock's width. |  |
| 137 | `8a2719fa3` | Dock figure | Dock: only one Deadpool while the rows are up | Only one figure while the rows are scrolled up; a second one could appear over a tile. |  |
| 138 | `f9ddc5db6` | Day and night | Wallpaper: Auto Change brings random day and night pictures back | Auto Change unlocks a picture fixed for the day or the night, so that both are random again. |  |
| 139 | `861cac8da` | Weather | Weather card: warns of rain, very bad air and fog | One line warns of rain within six hours, fog within twelve, or an air quality index of 300 and more. |  |
| 140 | `ba367981f` | Tonight | Tonight card: what was left half watched, and when it ends | In the evening the middle card shows what was left half watched and when it ends. Under ten minutes left is skipped. New file `Tonight.java`. |  |
| 141 | `37ca62757` | Sleep timer | Sleep timer: hold the sun or moon button | Hold the sun or moon button: the TV turns off after 30, 60 or 90 minutes, with a warning in the last one. It is an accessibility service which is on only while a timer runs. New file `SleepTimer.java`. Needs `WRITE_SECURE_SETTINGS`, see MY-TV.md. |  |
| 142 | `cbd77b1ae` | Launcher Settings | Launcher Settings: name, weather city and how often Deadpool talks | The name in the greeting, the weather's city and how often the figure talks, set with the remote. New file `Place.java`. |  |
| 143 | `daf8b710b` | Weather | Weather card: the warning comes and goes | The warning comes for seven seconds in every twenty, and fades. |  |
| 144 | `07c8eece7` | Tonight | Middle card: words easier to read on a bright picture | A darker shade behind the words, for bright pictures. |  |
| 145 | `140600cd5` | Cards | Home cards: nearly square, each with its own layout | Nearly square cards, each with its own layout. | Too small; the next commit makes them bigger and wider. |
| 146 | `e0588e87a` | Cards | Home cards: bigger, with gaps, across the whole width | Bigger cards with gaps, across the whole width. |  |
| 147 | `d0d92da82` | Cards | Home cards: 10 percent wider | Ten percent wider. | Final width. |
| 148 | `a36a36154` | Cards | Home cards: the outer two a little further in | The outer two stand a little further in. |  |
| 149 | `0b0ecb9f6` | Wi-Fi | Wi-Fi QR: says Scan to Connect | The QR code says Scan to Connect, and how. |  |
| 150 | `2dec28e32` | Weather | Weather card: AQI, PM2.5 and PM10 in small capsules | The air quality index, PM2.5 and PM10 are small capsules, also in the closed card. |  |
| 151 | `2d3879043` | Top bar | Top buttons: the capsule sits a little higher | The icons sit a little higher, level with the greeting and the clock. |  |
| 152 | `68260004c` | Weather | Weather card: a colon in the AQI, PM2.5 and PM10 capsules | A colon in the three capsules. |  |
| 153 | `8f8f06f93` | Surprise Me | Surprise Me: 2,800 titles, none twice before all have come, and more moods | Made for a list of thousands: read in the background, any title with the same chance, and none twice before all have come. New file `Deck.java`. In this repository the list is three examples. |  |
| 154 | `5179de638` | Surprise Me | Surprise Me: OK plays the title on the card, holding OK always spins | OK plays the title on the card and holding OK spins, also in the evening. |  |
| 155 | `174ffe3e4` | Dock | JioHotstar tile: hotstar in a lighter Raleway | A lighter font on the JioHotstar tile (a placeholder here). |  |
| 156 | `91113d734` | Surprise Me | Surprise Me: wide pictures show whole, no sides cut off | Wide pictures show whole instead of losing their sides. |  |
