# Changelog

What changed in each TrueCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/TrueCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.29.6 (2026-12-30)

Checked before this release was published, with test copies that can't use the internet and a made-up server on a computer, and without a crash of TrueCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one: updated from 0.29.5 with the app lock on, where the PIN and the sign-in were kept; typing in the shell after turning the page; the app lock turned off and on again, each with a restart; pages at the largest text upright, and on their side at the largest and at the normal text. **On an Android emulator,** with copies that measure every page: German and French at the largest text upright, German on its side at the largest and at the normal text, with the menus, lists and questions open; and once a changed setting brought back from an exported file. **Not tried:** a real TrueNAS server and a real finger.

### Fixed
- **A disk's graphs can show the last month with large text too.** "Month" had no room on the line and couldn't be tapped.
- In the shell, typing goes on after the button that turns the page. Before, the typing field lost its place, and with a real keyboard Enter could press Back.
- **With large text or the phone on its side, menus and lists at the bottom of the screen scroll to their last row.**
- With large text, titles, names, settings and buttons get more lines instead of ending in dots.
- The bars at the top and bottom of the screen keep readable icons while a list or menu is open.

## v0.29.5 (2026-12-29)

Checked before this release was published, with a stand-in for a TrueNAS server. On a Samsung Galaxy S9: the update from 0.29.4 with the PIN and a login, a wrong PIN, the PIN page on its side, turning the lock off and on, and a restart; the five main pages; an app started and stopped; the shell with quick input, several pasted lines, words that the keyboard puts together or replaces, the phone turned, and the app lock coming on while it was open; "Retry" after a refused sign-in; the question before uninstalling an app, in German with large text, upright and on its side. On an Android emulator, in German with large text and some of them with the largest: the questions about starting over, a forgotten PIN, uninstalling, updating and stopping an app, a certificate that is new or has changed, going back to an earlier version, an alert, a new dataset, its size limit, and importing settings. **Not tried:** a real TrueNAS server, a real fingerprint or screen lock, and a phone with a separate security chip.

### Fixed
- **Quick input arrives whole in the shell, and once.** What the keyboard gave right after each other could reach the shell double or not at all: "ls" and a space became "lsls ". On a Galaxy S9, with letters 8 to 20 milliseconds apart, 0.29.4 got none of 12 lines right and this version all 12; a word with its space 2 to 47 milliseconds after it, 7 of 16 and all 16. About one and a half seconds after you stop typing, the keyboard field starts afresh. A letter that falls into just that moment, some hundredths of a second, can still get lost.
- **Every question can be read to its end with large text.** Upright, the end could be out of reach: "Uninstall" didn't show that the data can't be brought back, nor the field where you type the app's name. With large text or the phone on its side, title and words now scroll together and the question is wider. Long buttons stand under each other.
- The notice about settings that can't be read looks like TrueCtrl's other questions.

## v0.29.4 (2026-12-28)

Checked before this release was published, with a made-up TrueNAS on a computer and test builds shrunk like the released one, without a crash of TrueCtrl.

On a Samsung Galaxy S9: the update from 0.29.3 with the app lock on, where the PIN and the server were kept, also after a restart; a wrong PIN, the PIN page on its side in English, German and Dutch, Cancel and Back while the lock is saved, and the lock off and on again. A refused sign-in while TrueCtrl was closed: one sign-in and one notification, then three more checks without a request; opening the app asked once, and Retry once more; after the right answer, and after the right password was saved, the notification was gone and the checks went on. A proxy's sign-in page in between stopped nothing. Removing the server took the notification away. The configuration backup: written whole when Android ended TrueCtrl behind its file page, also with the PIN given 25 seconds later, and of the right one of two servers; when a made-up storage app refused, TrueCtrl said so, left no file, and an earlier file stayed as it was. The settings file the same way, except over an earlier one. The settings with large text, in English and German.

On an Android emulator: background checks without internet, and none behind a Wi-Fi's sign-in page, where "Check now" said so.

**Not tried:** a real TrueNAS, a real fingerprint, and a phone that is really full.

### Fixed
- **Background checks also run while the internet is down.** They waited for a network that reaches the internet, so your TrueNAS at home wasn't checked just then. The other side of it: on a Wi-Fi without internet, a server you reach through the internet can now be reported as not reachable. On a Wi-Fi with a sign-in page, such as in a hotel, no check runs until you have signed in there, and "Check now" says so.
- **A sign-in that the server refused isn't sent again by itself.** After a wrong password or API key, TrueCtrl's pages and background checks kept sending it, and a server can block you after a few tries. Now TrueCtrl stops, says why, and shows "Sign in again" and "Retry". Retry, pulling one of the five main pages down and opening the app each ask once more. When a background check finds it, one notification says that the checks have stopped.
- **A sign-in can't stay locked when you turn the app lock off.** Each saved sign-in was read twice; if the phone's secure storage failed just at the second reading, it stayed encrypted with the lock that was going, and TrueCtrl would have asked you to sign in again. Found by reading the code, not seen on a phone.
- **Turning on fingerprint unlock asks for your app PIN first.** Before, somebody who got hold of the unlocked phone and could add a fingerprint to it could keep a way into TrueCtrl.
- **The PIN page fits a phone on its side**, with the digits next to the dots. The keys no longer lose their background after a wrong PIN, and a long message that goes away doesn't move them. While a PIN is being saved the page says so, and Cancel and Back wait for it. In 0.29.3, a tap on Cancel while turning the lock off was being saved cancelled it: the lock stayed on, and nothing was lost.
- **The explanations in Settings and the lines under a name are no longer cut off** after three lines.
- A long name of a setting isn't cut off after two lines any more with large text.
- The configuration backup is saved also when Android ends TrueCtrl behind its file page, with the two choices you made. That could leave an empty file.

## v0.29.3 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up TrueNAS server. A build like the released one, updated from 0.29.2 with the app lock on: the PIN and the server were kept, and a wrong PIN was refused; the lock was turned off and on again, with a restart after each. The configuration backup in such a build: an ordinary one arrived whole; with an earlier backup picked again and a server that refused, sent a web page or stopped halfway, that file stayed whole and TrueCtrl said that nothing was saved; a good answer replaced it completely; with a new file and a server that refused, no file was left. A test build with files damaged on purpose: with the lock file damaged in one place, the PIN kept working; with the settings or both lists of servers damaged, TrueCtrl said so, "Try again" worked once the files were good again, and "Start over" set the damaged files aside and kept the lock; with one list damaged, the server was still there; "Forgot PIN?" erased everything, with a made-up confirmation in place of the phone's screen lock; the copy of the configuration backup inside TrueCtrl was gone after saving and after a refusal, and one left behind was gone after a restart. Not tried: a real TrueNAS server, a real fingerprint or screen lock, a phone with full storage, the lock file damaged in both places, notifications that arrive while the settings can't be read, and removing the last server while damaged files are set aside.

### Fixed
- **Servers and settings that can't be read no longer look like none.** Android reads a damaged file as an empty one, so TrueCtrl could show its first page, and a server you then added took the place of the others. Now your servers are kept in two places with a checksum. If one is damaged, the other counts. If both are, or the settings can't be read, TrueCtrl says so, writes nothing and lets you try again or start over. Until then "Hide in screenshots" and "Hide in recent apps" count as on, and the background checks wait instead of being cancelled. Notifications that TrueNAS pushes while the settings can't be read are not shown, and not later either.
- **What can't be saved is said.** With full storage, a new server, "Read-only mode" or another setting seemed saved and was gone after a restart. TrueCtrl now says that it wasn't saved, and everything stays as it was. A server and its sign-in are saved together or not at all.
- The settings file isn't saved while your settings or servers can't be read. It would have held the standard settings or no servers.
- Replacing a saved file never deletes the old one first.
- **A failed configuration backup no longer deletes an earlier one.** When you picked an existing file for TrueNAS's configuration backup and the server couldn't be reached or refused, that file was deleted. Now the backup is downloaded and looked at inside TrueCtrl first, and only then goes into your file; the copy inside TrueCtrl is deleted right after. When nothing was written, a file you picked is only removed if it's empty.

### Security
- **The app lock only goes off once that is saved.** On a phone with full storage, turning it off could delete its keys although "off" wasn't saved, and at the next start no PIN opened the lock any more. Now the lock stays on, your PIN keeps working, and TrueCtrl says so.
- **A damaged lock file no longer opens the app.** Android reads such a file as an empty one, so TrueCtrl took it for "no app lock". The lock is now saved in two places with a checksum. If one is damaged, the other counts and your PIN keeps working. If both are, the app stays locked.
- When you remove your last server, damaged files that were put aside are deleted too: a sign-in can be in them.

## v0.29.2 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up TrueNAS server. A build like the released one, updated from 0.29.1 with the app lock on: the PIN and the login were kept, also after a restart, and a wrong PIN was refused; turned on its side and back, a page kept what was typed on it; the Storage shortcut opened its page after the PIN. A test build with made-up failures of the secure keys and a made-up fingerprint: with the PIN's key failing, nothing on the phone changed, and the PIN worked again once the key did; the fingerprint opened the lock and a new PIN was chosen; with the fingerprint failing too, the reset kept the server, and TrueCtrl asked to sign in again, which then worked; until then nothing went to the server; the old PIN was refused and the new one opened the app after a restart. With the secure storage only not answering, the sign-in stayed as it was, TrueCtrl said so, and it signed in by itself once the storage answered again. Not tried with TrueCtrl: typing the PIN while the secure storage only doesn't answer, a phone that really lost its key, a real fingerprint, the reset with a real screen lock, a real TrueNAS server, signing in with a password instead of an API key, the ntfy token with the secure storage failing (that part was checked with a unit test only), and the new pages in Dutch, German and French.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. TrueCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your servers and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- **A saved API key or password that can't be opened is never thrown away.** It stays exactly as it was saved until you sign in again, and nothing is sent to TrueNAS without it. The same goes for the ntfy token of the disk checks: while it can't be opened, new disk warnings aren't posted to ntfy (and not posted later either), but this phone still notifies you. The settings page says so, and lets you type the token again or say that there is none.
- Changing a server can no longer save an empty API key over one that can't be opened, or send it (not tried on a phone).
- Turning the phone no longer empties what you were typing on a page.
- A shortcut from the home screen waits until TrueCtrl's first page is there.

### Security
- New keys for the PIN and your sign-in are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- What TrueCtrl keeps on the phone to open faster is never saved unencrypted any more. Without a key it isn't saved.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v0.29.1 (2026-12-23)

Seen on a Galaxy S9 with the code of this version, in English, with a stand-in for a TrueNAS server: the update from 0.29.0 with the sign-in kept and the PIN still working, also at the second start; the reset with both questions, after which nothing was left; and a reset that was cut off, finished at the next start. Not tried: push (so also not giving up the push address at ntfy), a phone with its own screen lock (you then confirm with that first), and the other languages on the phone.

### Changed
- **"Forgot PIN?" erases everything TrueCtrl keeps on the phone:** every server with its API key or password, the data kept on the phone, your ntfy server, topic and token, the push address and settings. Until now the ntfy server and topic and the push address stayed readable. The page lists what goes and asks twice. The reset is written down first, and one that was cut off is finished at the next start. With push on, the push address is also given up at ntfy.

## v0.29.0 (2026-12-22)

Checked on a phone before this release was published: changing the settings of an app, the versions to go back to, and the shortcuts, against a stand-in for TrueNAS; the pages in four languages, light and dark, with large text and in landscape. Going back to an older version was looked at up to the question, not carried out. Not checked against a real TrueNAS.

### Added
- **Change an app's settings** (System › Apps › the app › Change settings): the same form as installing, filled in with what the app uses now. Only an app from the catalog has one; a custom app keeps its own configuration.
- **Go back to an older version of an app**, from the versions TrueNAS still has, with the choice (off unless you turn it on) to roll its data back to the snapshot of that version too. It is asked first.
- **App shortcuts:** hold the TrueCtrl icon for Alerts, Storage and Apps. With the app lock on, the lock comes first.

### Changed
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glow around the ring on the Overview** is drawn without a blur now. It looks the same.
- Rows with a switch show their icon in the same tile as the other rows.

## v0.28.0 (2026-12-22)

Checked on a phone (Android 16) against a stand-in TrueNAS: all five tabs in English, Dutch, French and German, light and dark, at large text and in landscape; installed over 0.27.3 with a server set up, which was still there afterwards.

### Added
- **Tap the tab you're on to go back to the top** of its page, on all five tabs (also on the side rail in landscape).

### Changed
- **Plain HTTP only on your own network.** A new server with an `http://` address is now only accepted when the address is a private one (your home network or a VPN); for an address on the internet TrueCtrl says why and asks for the `https://` address. Servers you already added keep working.
- **A note under the username** when you sign in as `root`, `admin` or `truenas_admin`: these are full administrators, and a separate TrueNAS user for TrueCtrl with only the roles it needs is safer.
- **The keyboard is asked not to learn** what you type in the app.
- **"TrueCtrl" at the top** is written like the name of every other Ctrl app (it read "TRUE/CTRL").
- **Releases are now also signed with APK Signature Scheme v3**, with the same key as before: updates install as usual. Each build is checked for libraries with known flaws and for permissions that weren't there before, and the unit tests must pass before a release is made.

### Fixed
- **The Overview cut its totals** ("43.0 GiB / 64…"): the Memory and Storage cards show the amount in use with the total under it, and are equally tall.
- **Apps with an upgrade ended in "Upgrade to"** with nothing after it on TrueNAS 25.04 and later, which no longer names the new version in the app list: they now say "Upgrade available".
- **The name of the tab you're on often stayed hidden** in the bottom bar after switching tabs; it now shows whenever it fits.
- **Large text:** the Pools / Datasets / Disks switch keeps each name on one line instead of breaking "Datasets" in two.

## v0.27.3 (2026-12-22)

### Changed
- **A different example address.** The example in the address field, in its error message and in the README is now another made-up address, in every language. Nothing else changed.

## v0.27.2 (2026-12-15)

Checked on a phone with a debug build before this release was published, without a server: the setup screen in large text, landscape and Dutch, and coming back after Android closed the app. The other fixes are the same as in the Ctrl apps checked on the phone, and are checked here in code and unit tests.

### Fixed
- **Large text and larger display size:** every tab of the bottom bar stays whole and tappable. The selected tab's name shows only when it fits; the tab keeps its name for TalkBack either way.
- **Landscape:** screens keep clear of the navigation buttons and the camera cutout at the side of the screen; the background still runs edge to edge.
- **Empty and error messages** stay clear of the bottom bar and scroll when large text doesn't fit them on screen, so their button is always reachable.
- **Settings switches** show their whole explanation instead of cutting it after three lines.
- **Password managers** no longer offer to save secrets that aren't your login (API keys, dataset passphrases, apps' secret settings, the ntfy token and what you type into the shell).

## v0.27.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.27.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** A pool that is exactly 42 % full tells you not to panic.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.26.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.25.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn stack of pink disks on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own pink, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.24.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.24.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.24.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.23.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "TrueCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.22.2 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in TrueCtrl's own colour.

## v0.22.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets TrueCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **The Overview opens on a glowing ring.** The CPU load is now a big number inside a ring that fills to that load, with the thread count under it, like the ring in AdCtrl. The load bars and CPU model are still under it.

## v0.21.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** TrueCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** TrueCtrl's accent is now pink instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint pink glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly. Section names are no longer in capitals.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.20.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on TrueCtrl's lock screen and reset it. That didn't reveal your sign-ins (they're removed), but it let anyone wipe your servers and turn the lock off. Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is removed. If your phone has no screen lock at all, the reset works as before. The warning about what gets removed is unchanged.
- **A web shell can't stay open by accident.** Tapping Reconnect in the shell while it was still connecting could leave the earlier, signed-in shell connection open on your TrueNAS, with nothing in the app attached to it, until Android closed TrueCtrl. Now a shell that's replaced or closed while it's still connecting never opens, or is closed straight away.

### Fixed

- **Background checks use your pool warning level.** When a background check ran while TrueCtrl wasn't open, it could use the default 80% pool-full warning instead of the level you set in Settings. It now always reads your saved setting.

### Changed

- **Two settings screens open more smoothly.** Disk health settings (the ntfy access token) and editing a server (whether an API key is saved) no longer decrypt saved secrets on the main thread while the screen opens; it happens in the background. The token field and the "key saved" hint fill in a moment later, and "Save and send test" waits until the saved token has been read, so it can't clear it by accident.

## v0.20.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Uptimes and durations use your language's short units.** Uptime on the Overview and System pages, the UPS runtime and the scrub "time left" and "took" lines were always written with English letters (like "14d 2h"). They now use the phone's own short units, so French shows "14j 2h", German its own abbreviations, and English stays as it was.
- **More task states in your language.** A protection task whose last run is pending, on hold or aborted showed TrueNAS's English word; these three now come in Dutch, French and German too. Other unusual states still show as TrueNAS sends them.
- **Built-in admin roles in your language.** Users and groups with the Full admin, Sharing admin or Read-only admin role now show that role in the phone's language; other roles still show TrueNAS's own name.
- **Deleting several snapshots** that partly fails no longer shows an English "3 of 5" in front of TrueNAS's error; it shows "3/5".
- **Dutch strings that were missing.** The console keys, "Apps", "Scrub" and "Resilver" percentages and the shell title are now in the Dutch file too (they read the same as in English).

## v0.20.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **TrueCtrl in French and German, following the phone's language.** With the phone set to French or German, every screen, message and notification of TrueCtrl is in that language (French with the polite "vous", German with the informal "du"); Dutch and English stay as they were, and any other language still gets English. Under Settings > Apps > TrueCtrl > Language you can also pick English, Dutch, French or German for TrueCtrl alone. TrueNAS's own names and technical words (pool, dataset, snapshot, scrub, resilver, vdev, ZFS, SMB, NFS, iSCSI, the role names), the menu paths of the TrueNAS web UI, units and the app name are not translated, and what the server itself sends (alert texts, app and service names, TrueNAS's error messages) stays as TrueNAS writes it. The translations were written with this release and have not been read on a phone yet: tell me where a word is off.

## v0.19.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **"Pool can be upgraded" in the attention list, and upgrading a pool from the app.** After moving to a newer TrueNAS, a pool keeps working with the ZFS features it had; TrueNAS then says it can be upgraded. The Overview's attention list now shows that as a low-priority note per pool (only for a pool that is otherwise healthy), and the pool's page has a **ZFS features** card that explains it. **Upgrade pool** turns on every feature this TrueNAS version supports. Because that can't be undone, and an older TrueNAS version can't open the pool afterwards, you have to type the pool's name first. It needs a user with the Pool Write role and is hidden in read-only mode. Before, the pool page only said upgrading was done in the web UI (and in practice never showed it, because TrueNAS only reports it when asked). Uses `pool.is_upgraded` and `pool.upgrade` as documented for TrueNAS 25.10. Not run on a phone or against a server yet.
- **Take a disk offline, bring it online, and replace a disk.** Every disk in a pool's layout now has a menu (the three dots) with **Take offline** (for a disk that's online), **Bring online** (for one that's offline) and **Replace**. Replace lists the disks TrueNAS reports as not in use, with size, model and serial number, and marks a disk that still belongs to an exported pool. Before anything happens you type the new disk's name, and the question spells out that everything on the new disk is erased and that the pool resilvers. The resilver then shows with its progress on the pool, as a scrub does. Tapping the row still opens the disk's page. Needs the Pool Write role; hidden in read-only mode. Uses `pool.offline`, `pool.online`, `pool.replace` and `disk.details` as documented for TrueNAS 25.10. Not run on a phone or against a server yet: try it first on a test pool, not on the pool your services use.

- **Virtual machines and containers.** System has a new **Virtual machines and containers** page. It lists your VMs (state, CPUs, memory, whether they start on boot) and your containers (state, image, memory, address), refreshed every ten seconds while it's open. Tap one to **Start** it, or to **Shut down**, **Restart** or **Power off** a running one; those three ask first, and Power off says plainly that it's like pulling the plug. Needs the VM Write role for VMs and the Virt Instance Write role for containers; without them, or in read-only mode, the page only shows. VMs use `vm.query`, `vm.start`, `vm.stop`, `vm.restart` and `vm.poweroff` as documented for TrueNAS 25.10. Containers use `virt.instance.query`, `.start`, `.stop` and `.restart`, checked against the TrueNAS 25.10 source because the public documentation only has the query; the section only appears when your TrueNAS offers those methods. Not run on a phone or against a server yet.
- **Download the configuration backup.** System › **Configuration backup** saves TrueNAS's configuration file (settings, users, shares, tasks; not your data) to a place you pick with Android's file picker. Two switches, both off to start with, add the secret seed and root's SSH keys, as the web UI offers. The file comes straight from your server over the same checked connection (pinned certificate included) and goes nowhere else; if the download fails, the empty file is removed again. Full Admin only, and hidden in read-only mode. Uses `core.download` with `config.save` as documented for TrueNAS 25.10. Not run on a phone or against a server yet.
- **Users and groups.** System › **Users and groups** lists the server's users and groups; built-in system accounts are hidden until you switch them on. Tap a user for the ID, groups, TrueNAS roles, whether the account is locked, password and two-factor sign-in, API keys, SMB, SSH and sudo, home folder, shell and e-mail; tap a group for its members and roles. This page only shows: accounts are still made and changed in the web UI, and password hashes are never read. Uses `user.query` and `group.query`.
- **UPS status.** System › **UPS** shows whether the UPS service runs, TrueNAS's own UPS alerts (on battery, battery low, lost contact), the newest readings TrueNAS has (battery charge, runtime, load, input, output and battery voltage, temperature; whichever your UPS reports) and how the UPS is set up (name, connected here or shared by another server, driver and port, when TrueNAS shuts down). TrueNAS has no "UPS status" call, so the readings come from its reporting graphs (`reporting.netdata_get_data`) and can be a minute or two old; the setup comes from `ups.config`.
- **iSCSI overview.** System › **iSCSI** shows the service, every target with its LUNs (which extent, which zvol or file), portals, allowed initiators and networks, all extents, and who is connected right now. Read-only: nothing can be changed here. Uses the `iscsi.*.query` methods, `iscsi.global.config` and `iscsi.global.sessions`.
- **Audit log.** System › **Audit log** shows TrueNAS's audit log, newest first: what happened, who did it, from which address and whether it worked (failures in red). Pick the part of the log (TrueNAS, SMB, sudo, system), show only failed entries, load older entries a hundred at a time, and tap an entry for everything TrueNAS recorded about it. Uses `audit.query`.
- **Boot environments.** System › **Boot environments** lists every TrueNAS version still installed on the boot pool, with which one runs now and which one the next boot uses. Tap one to use it for the next boot, to keep it (so the updater doesn't clean it up) or to delete it; deleting asks you to type its name, and TrueNAS refuses the running one. Needs the Boot Environment Write role. Uses `boot.environment.query`, `.activate`, `.keep` and `.destroy`.
- **Cron jobs.** System › **Cron jobs** lists the server's cron jobs with their command, schedule in words and user. Tap one to run it now (after a question that shows the command) or to turn it on or off. Making and editing cron jobs stays in the web UI. Needs the System Cron Write role. Uses `cronjob.query`, `.run` and `.update`.
- All of the pages above are new and were built from the TrueNAS 25.10 API documentation without a server or phone to try them on. Each one only appears when your TrueNAS and your user offer it, and every change is refused in read-only mode like all others.

- **Export and import your settings.** Settings has a new **Settings file** section. **Export settings** saves a small file with your warning limits, the two "hide" switches, your notification choices (how often, which events, from which alert level) and, per server, its name, read-only mode and Proxmox VM number. **Import settings** reads such a file, shows line by line what would change, and only changes it after you confirm. The file never holds API keys, passwords, the ntfy topic or token, the app PIN or trusted certificates. An import never adds a server, never trusts a certificate, never allows an unencrypted connection, and never turns off the app lock, read-only mode or a "hide" switch; the switches that turn background checks, push and disk health on or off are left out too, because they need a permission or a sign-in on the phone itself. Not run on a phone yet.

- **TrueCtrl in Dutch.** The whole app is translated into Dutch (Belgian Dutch, informal). Android picks the language from your phone: set to Dutch, TrueCtrl is in Dutch; any other language gives English. There is no language switch in the app. Technical names (pool, dataset, scrub, snapshot, SMB, the names of TrueNAS roles and menus) and units stay as they are, and text that comes from TrueNAS itself (alerts, job names, error details) stays in the language TrueNAS sends it in. Not seen on a phone yet, so a line that doesn't fit its space or reads oddly is possible: please report it.

### Changed

- **Connecting reads a longer list of what your user may do.** To know which of the new pages to offer, TrueCtrl asks TrueNAS about fifteen more groups of methods when it first connects. The answer is remembered while the app runs, as before, so this only costs a moment on the first connection after opening the app.

## v0.18.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** TrueCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Performance

- **Snapshots, the app catalog, datasets, disks, installed apps and jobs only draw the rows on screen.** These lists sat in a scrolling list that held the whole card as one single item, so every row was built at once: thousands of snapshots of one dataset, or the few hundred apps of the catalog, made the page slow to open and to scroll. Each row is now its own list item. The cards look the same: every row draws its own piece of the card (rounded top on the first row, rounded bottom on the last, the outline at the sides, the dividing line where there was one), and the section title and the note under a card belong to its first and last row.
  - **What can look or behave differently:** nothing is meant to. Things to look at on the phone: the card outline and corners where two rows meet (a hairline gap or a doubled line would be a mistake), the space above and below each card, the lines between rows (snapshots, disks, catalog and apps have them; datasets and jobs have none, as before), selecting several snapshots with a long press and scrolling while they are selected, the catalog while typing in the search box (the list now keeps the same app at the top of the screen where it can, instead of the same distance from the top), and a job moving from **Running** to **Recent**.
- **Datasets are grouped by pool once per load** instead of on every redraw of the Storage tab.
- **Catalog icons are remembered while the app runs.** With images turned on, an app's icon was downloaded and decoded again every time its page was opened. Decoded images are now kept in memory (at most 8 MiB, the least recently used dropped first; full-size screenshots are too big and are not kept) and reused. Nothing is written to storage, nothing new is downloaded, and images still load only after you ask for them.

### Changed

- **Newer build tools and libraries; nothing changes in how TrueCtrl looks or works.** TrueCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines-android 1.10.2 → 1.11.0. Everything else stays at its version. No library was added, and CI's Google-free dependency audit still runs on every build.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions TrueCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. TrueCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. The key and the signature scheme (v2) are the same as before, so updates install as usual. Nothing in the app changed.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause was reproduced on DateCtrl: with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home (builds take a minute or two longer), and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## v0.17.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **Encryption at rest for what TrueCtrl keeps about your servers.** These files are now stored encrypted on the phone: the offline copies for each server (`cache/overview-<server>.json`, `storage-`, `datasets-`, `protection-` and `sharing-<server>.json`: system details, alerts, pools, disks, dataset names, snapshot and backup tasks, shares and connected SMB sessions) and the notes the background checks keep for each server (`notify/<server>.json` and `disk-health/<server>.json`: which alerts, failures and disk problems were already notified, when the last check ran). They're sealed with AES-256-GCM under a random 256-bit data key. That key is stored in `data.key` in the app's private storage, itself encrypted by a key in the Android Keystore that can't be exported (made in the StrongBox security chip when the phone has one). It needs no PIN or fingerprint, so background checks keep working while the phone or the app is locked. It has nothing to do with the app lock, and the key that encrypts your saved sign-ins is not touched.
- **What this protects, and what it doesn't:** a copy of the app's files taken off the phone (a backup image, a forensic copy, another app that got hold of the files) no longer shows your guests, storage and check history in readable form. It does not protect against something that controls TrueCtrl while it runs: the data key is in the app's memory then.
- **Moving over is automatic and can't lose anything that matters.** The first time the updated app starts, each existing file is sealed in the background: the sealed copy is written next to it and synced to storage, read back, decrypted and compared byte for byte, and only then moved over the original in one step. If anything fails, or the app is stopped halfway, the original file stays in use and it's tried again at the next start. New saves are sealed from then on. Files of both kinds are read, so nothing changes on screen.
- **If the key is ever lost** (the Keystore key is gone, or a sealed file is damaged), a sealed file can't be opened. Because everything in these files comes from your TrueNAS, TrueCtrl then treats it as "nothing saved": the file is deleted and the data is read from the server again at the next refresh. For the background check that means it starts fresh, so a warning that is still true can be notified once more. Nothing is asked and nothing on your server changes. The `data.key` file itself is never replaced; while it can't be read, TrueCtrl goes on saving ordinary files exactly as before this change. The same happens on a phone whose Keystore doesn't work at all.
- **Not encrypted, on purpose:**
  - **The list of servers** (name, address, user name, certificate fingerprint) and **which server is open**: plain settings that are read at once on the main thread when the app starts, before anything can be drawn. Sealing them would put the secure hardware in that path and slow every start down, or show the set-up screen for a moment while the key loads. API keys, passwords and the ntfy access token in the same file were already encrypted and are not touched.
  - **The push registration with ntfy** (the push address and the secret token that proves a message comes from ntfy): read at once, on the main thread, every time ntfy hands over a message. If it couldn't be read, push would stop until TrueNAS's alert service is set up again, so it stays as it was.
  - **Settings** (theme, notification and disk-health choices, the ntfy server and topic for disk warnings, app lock choices) and the small note that the app lock is off: not content, and the note has to be readable at once at start.
  - **The app lock's vault**: already encrypted, not touched.
  - **The method list** TrueCtrl remembers between reconnects: only ever in memory, never on storage.
  - **WorkManager's own database** (Android's schedule of the background checks): a database of the library, not TrueCtrl's content.
- **No going back to an older version with these files:** TrueCtrl 0.16.0 and older can't read sealed files. If you install an older version over this one, it finds nothing it can read and starts without the offline copies and with a fresh background check (it reads everything from the server again); it does not crash on them as far as the code shows, but that was not tried. There is nothing to export first: your servers and sign-ins are stored as before and are not affected.
- **What you might notice:** nothing, apart from the points above. The first Keystore use happens in the background, so on phones with a slow security chip the last known state can appear a moment later after a cold start.

## v0.16.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **Home-screen widgets:** the **TrueNAS pools** and **TrueNAS alerts** widgets are gone. After updating, Android removes them from your home screen (or shows them as unavailable; remove them by hand). The Overview in the app still shows pool health and usage, alerts and what needs attention.
- **Quick Settings tile:** the **TrueNAS** tile is gone.
- **Their saved data:** the summary the widgets and the tile kept for each server (server name, pool names, health and alert counts, in a file called `health.json`) is deleted the first time the updated app starts, and is no longer written after each refresh and background check. Notifications and background checks themselves are not affected.

### Performance

- **Faster start without the app lock:** at start TrueCtrl read its settings store on the main thread, before the first screen, to know whether the app lock was on. It now keeps a small note that the lock is off and reads that instead. When there is no such note (the first start after this update, or when the lock may be on) the setting is read exactly as before, so the app still never shows unlocked for a moment. With a PIN set nothing changes: the PIN vault already answered at once.
- **Faster reconnects:** every time TrueCtrl came back on screen it downloaded the full method documentation of 24 parts of the TrueNAS API (`core.get_methods`) to know what your sign-in may do. That list is now remembered while the app runs and reused as long as TrueNAS reports exactly the same version and your user the same roles and shell permission; otherwise it's read again. It's kept in memory only, never on storage, and the **Retry** button always reads it again.
- **One request less per reconnect:** the check of the address (`GET /api/versions`) is done on the first connect and whenever the connection can't be opened, instead of before every reconnect. The first connect to a server, setting up a server and the error messages are unchanged.
- **Pinned certificates:** the secure connection setup for a server with a pinned (self-signed) certificate is no longer done on the main thread at start.
- **App catalog:** the search and category filter is no longer worked out again on every redraw, the app icon on an app's page is decoded at the size it's shown instead of up to 1280 pixels, and images reuse one download client instead of building a new one each.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.15.0 (2026-11-13)

### New

- **Update all apps:** System › Apps shows **Update all apps** when apps have a newer version. It lists them with the version you have and the new one, all ticked; untick the ones to leave alone, then tap **Update** (the ticked ones) or **Update all**, and confirm. TrueCtrl updates them one after another and shows each upgrade's own progress (pulling images and so on), what's waiting, done or failed, and a summary at the end. A failed app doesn't stop the others. You can leave the screen meanwhile; **Stop after this app** lets the running update finish and skips the rest. It needs the APPS_WRITE role, as single upgrades do.
- **Search and copy in app logs:** the live log of an app's container now has a search button that shows only the lines containing your text, highlighted, with how many match, and a copy button that copies the log (or only the matching lines). Logs are kept out of clipboard previews, as they can contain tokens or addresses.
- **Disk health warnings** (Settings › Notifications › Disk health, off until you turn them on): a separate background check, every 15 minutes to once a day, of pool status, the state and read/write/checksum errors of every disk in your pools, SMART self-test results (TrueNAS 25.04) and TrueNAS's disk alerts (SMART, disk temperature, pool status). Each new problem is notified once, problems already there when you turn it on included, and the notification goes away once it's fixed. **Check disks now** runs it at once, and each server shows when it was last checked and how many problems it found.
- **Disk warnings to your ntfy server** (optional, off by default): new disk warnings can also be posted to a topic on your own ntfy server, for your other devices. Enter the server, the topic and, if needed, an access token (stored encrypted, only sent over HTTPS), and tap **Save and send a test**. A self-signed certificate is shown with its fingerprint and pinned once you trust it.

### Changed

- **Longer app logs:** the log screen now keeps the last 5,000 lines instead of 2,000, says when older lines were dropped, and cuts single lines longer than 4,000 characters.
- With Disk health on, the general background check no longer notifies pool status and SMART alerts itself, so you don't get them twice.
## v0.14.11 (2026-11-13)

A security and privacy check-up. Nothing works differently, and you don't need to sign in again.

### Security

- **Sign-ins in the phone's security chip:** on phones with StrongBox (a separate security chip, such as Titan M on Pixels), the key that encrypts your saved API keys and passwords is now made inside that chip, and falls back to the normal Android Keystore on phones without one. This applies when the key is first made (a new install, or after clearing TrueCtrl's data); sign-ins you already saved stay encrypted with the key they have.
- **Checked build tools:** the build now also checks the SHA-256 of the Gradle build tool it downloads, as it already did for every library.

### Performance

- Reading a saved sign-in no longer opens the Android Keystore again each time, so background checks and the widgets connect a little sooner.

## v0.14.10 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters TrueCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## v0.14.9 (2026-11-05)

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's updates end in early 2027, so TrueCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.14.8 (2026-11-05)

### Fixed

- **Password managers can fill your sign-in and secret fields again.** Since 0.14.7 the server sign-in (API key, password, one-time password), the dataset passphrase and secret fields in app install forms had been hidden from every accessibility service that isn't a screen reader, which also kept password managers that fill through accessibility from filling them. Only the lock and PIN screens are hidden from those apps now. Other apps' floating windows stay hidden over all of these screens, as in 0.14.7.

## v0.14.7 (2026-11-05)

A security update. Nothing changes in how TrueCtrl works.

### Security

- **No other app's floating window over the PIN, key and confirmation screens.** While the lock screen, PIN entry or change, "Forgot PIN?", the server sign-in (API key, password, one-time password), the dataset passphrase, an app install form with secret fields or a confirmation (like deleting a dataset) is showing, Android hides other apps' floating windows (chat heads, screen filters, overlays), so none can cover the screen or trick you into tapping the wrong button. They come back as soon as that screen closes and work as usual everywhere else, including in the shell. This uses Android's "hide other apps' floating windows" permission, which is granted at install without a prompt.
- **PIN, key and passphrase screens are hidden from apps that misuse accessibility** (Android 14 and newer). Real accessibility tools such as TalkBack still read them; other apps with accessibility access can't see the PIN pad, the API key, password or one-time password fields, or a dataset passphrase.
- **Stricter intent matching** (Android 16 and newer). Other apps can only start TrueCtrl through the actions it declares. The launcher, the widgets, the Quick Settings tile and push from ntfy work as before.

### Project

- **Verified dependencies:** every library and plugin the build downloads is now checked against SHA-256 checksums in the repo, and the build stops if anything doesn't match.
- **Provable releases:** from this release on, the release notes list the APK's SHA-256, and each APK has a signed build provenance attestation from GitHub. The README's "Is it safe to install?" section shows how to check both.

## Project updates (2026-11-05)

Changes to how the app is built and released. Nothing changes in the app.

- **Every release is now provable.** From the next release on, each APK gets a signed build provenance attestation from GitHub, showing it was built by this repo's workflow from the tagged commit, and the release notes list the APK's SHA-256 checksum.
- **The build workflows are audited.** A new check runs [zizmor](https://docs.zizmor.sh) on every workflow change, and every workflow now starts with no permissions and gives each job only what it needs.
- **Code scanning.** CodeQL now analyses the app's code every week and on every app change; results go to the repo's Security tab.
- **Groundwork for verified dependencies:** a manually started workflow writes the checksums of every library and plugin the build downloads, so the build can refuse anything that doesn't match.

## v0.14.6 (2026-11-05)

### Security

- **Widgets and the Quick Settings tile no longer show your server while TrueCtrl is locked.** With the app lock on, the TrueNAS pools and alerts widgets and the TrueNAS tile used to keep showing the server name, pool health and usage, and the number of alerts on the home screen and in Quick Settings, even while TrueCtrl itself asked for the PIN. Now, while the app lock is locked, they only say that TrueCtrl is locked. That also applies as soon as your *Lock again* time has run out while you were away, even before you open TrueCtrl again. They show the last check again the moment you unlock, and tapping them still opens TrueCtrl.
- Background checks and notifications work exactly as before while TrueCtrl is locked.

### Project

- **Build checks:** every build now verifies that the APK is signed with TrueCtrl's own release key, so a build signed with any other key can never be published as an update.
- **README:** the App lock section now says that widgets and the tile only say "TrueCtrl is locked" while the app is locked.

## v0.14.5 (2026-11-05)

A privacy and security check-up: one permission fewer and a stricter build.

### Privacy

- **One permission fewer:** TrueCtrl no longer asks for "run foreground service". A background library added it for long-running work that TrueCtrl never starts, so it was never used. Your list of permissions in Android's app info is now one shorter.
- **Release builds no longer write debug and info messages to the phone's log**, including any from the libraries TrueCtrl uses. TrueCtrl's own code never logged anything.

### Project

- **Stricter builds:** every build now checks that the Gradle wrapper is the official one, and checks that no Google library (Play services, Firebase, ML Kit) has slipped in through a dependency.
- **README:** a full permissions table with what each permission is for, a note that the shell uses a locked-down web view that only loads the terminal built into the app, the ntfy link under Privacy, and the Ctrl series list with all 28 apps.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## v0.14.4 (2026-11-02)

A security fix for the app lock, and a clearer, more beginner-friendly project page.

### Security

- **Nothing shows above the lock screen any more**: when TrueCtrl locked while a dialog, a bottom sheet or the shell was open (for example a confirmation, an app's actions sheet or the TrueNAS shell), that window could stay visible and usable on top of the lock screen. Dialogs and sheets are now hidden while TrueCtrl is locked and come back, still open, after you unlock. The shell closes its connection when TrueCtrl locks; tap **Connect again** after unlocking.
- **No server calls while locked**: TrueCtrl now refuses to connect to TrueNAS or send anything to it while the app lock is locked, on top of closing the connection when it locks. Background checks for notifications work as before.

### Project

- New **SECURITY.md** explaining how to report a security problem privately, which versions get fixes, and how releases are signed.
- New **issue forms** for bug reports and feature requests, with a reminder to remove server addresses, passwords and API keys before posting. Security problems go to a private report instead.
- README: clearer install steps (which file to tap on the Releases page), a new **Is it safe to install?** section with the signing certificate fingerprint and a permissions table, a **How TrueCtrl is made** section, the full Ctrl series list, a note that TrueCtrl isn't affiliated with iXsystems or the TrueNAS project, and the "Coming soon" screenshots section removed.

## v0.14.3 (2026-11-02)

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The thin border around bottom sheets was drawn in the wrong place: a grey rectangle cut across the open sheet (often right through its first row) and a loose rounded outline showed near the top of the screen. Sheets are now a plain card-coloured panel with rounded top corners and no outline; the dimmed background already sets them apart. This affects every bottom sheet in the app: option pickers in Settings (lock timeout, pool warning level, backup age), the snapshot actions sheet, the app actions sheet on the Apps screen, and the dataset picker when you add or edit a share. Dialogs keep their thin border, which was always drawn correctly.

## v0.14.2 (2026-10-25)

Crash fixes when leaving a locked app, safer catalog images, and plain HTTP for your own TrueNAS with password sign-in. (These changes were prepared as 0.14.1 and 0.14.2; 0.14.1 was never released on its own.)

### Fixed

- **No crash when leaving a locked app**: with the app lock set to lock as soon as you leave, pressing Back on the first screen or swiping TrueCtrl away from recent apps could make it crash while it closed, because the lock screen was drawn on a window that was already going away. The lock screen is no longer drawn while the app is closing; TrueCtrl is still locked and opens on the lock screen next time.
- **No crash from a failed background task**: an unexpected error in work that runs outside a screen (saving a setting, handling a push from ntfy, keeping the connection up) now only stops that one task instead of closing the app.
- **Leaving a screen while it loads**: leaving an app catalog page, the install form or a share's page while it was still loading could show a "couldn't load" error for a moment, and leaving a share's page while its service was being started could close the screen you'd just gone to. Leaving now simply stops the loading.

### Changed

- Internal cleanup: removed unused texts left over from earlier versions (no visible change).
- **Plain HTTP for your own TrueNAS**: you can now type an address with `http://` in front (for example `http://192.168.0.10`) for a TrueNAS you only reach on your home network or over a VPN like Tailscale. Without `http://` or `https://`, TrueCtrl still always connects over HTTPS, and it never switches from HTTPS to HTTP on its own.
- **Warning before the first HTTP connection**: before anything is sent to an `http://` address, TrueCtrl asks **Use an unencrypted connection?** and explains that your password and everything TrueCtrl shows or changes travel unencrypted, which is fine at home or on a VPN but risky anywhere else. Tap **Use HTTP** to go on. The choice is remembered for that server; changing its address asks again.
- **Password sign-in only over HTTP**: TrueNAS automatically revokes an API key that's used over an unencrypted connection, so TrueCtrl never sends an API key to an `http://` address. With an `http://` address the setup screen says so and asks you to choose **Password** (two-factor codes work as usual) or use `https://`.
- **Not encrypted label**: servers on plain HTTP show **Not encrypted (HTTP)** in **Servers** and under the server on your profile page.

### Security

- **Safer catalog images**: icons and screenshots from the app catalog are now scaled down until both sides fit in 1280 pixels (before, a small file with huge dimensions could still use a lot of memory and close the app), images whose size can't be read are skipped, and a download that stalls gives up after 30 seconds.
- **Less shared with image hosts**: when you tap **Show icon and screenshots**, the catalog's image servers are no longer told that the request comes from TrueCtrl and which version (no TrueCtrl User-Agent). Requests to your TrueNAS are unchanged.
- **Fewer exported components**: two receivers that AndroidX libraries add for developer and app-store tooling (profile installer and WorkManager diagnostics) are removed, so only the launcher screen, the ntfy push receiver and the Quick Settings tile can be reached by other apps.
- **Saved API keys stay safe**: if a saved server that signs in with an API key ends up with an `http://` address, TrueCtrl refuses to connect and tells you why, without sending the key, so TrueNAS can't revoke it.
- **No redirects**: when an `http://` address answers with a redirect to HTTPS (TrueNAS's **Web Interface HTTP -> HTTPS Redirect** is on), TrueCtrl doesn't follow it and tells you to use `https://` instead. Redirects are still never followed.
- **HTTPS stays as strict as before**: certificate pinning for self-signed certificates, the certificate check before anything secret is sent, and https-only images from the app catalog are unchanged.

## v0.14.0 (2026-10-25)

### New

- **App catalog**: **System › App catalog** (and a **Browse the app catalog** row under your installed apps) lists every app in the trains your TrueNAS uses, most popular first. Search by name, description or tag, and filter by category. Installed apps are marked.
- **App pages**: tap an app for its description, app version and catalog version, train, categories, maintainers, the versions you can install, its home page and source links (open in your browser) and its read-me.
- **Icon and screenshots on request**: they're hosted on the internet by the catalog, not on your TrueNAS, so TrueCtrl only downloads them after you tap **Show icon and screenshots** on that app's page (https only, at most 6 MiB per image).
- **Install apps**: **Install** opens a form built from the app's own questions, the same ones the TrueNAS web UI shows, in their groups and filled in with TrueNAS's defaults for that version. It covers text, passwords (masked, with a show button), numbers with their limits, switches, choices, paths and host paths (with a dataset picker), ixVolume or host path storage, ports, nested settings and lists you can add to and remove from. Settings that only apply to another choice are hidden and not sent, like in the web UI. A field type TrueCtrl doesn't know is shown as text or JSON with its default, so new catalog apps never break the form.
- **Checks before installing**: the application name (lowercase letters, digits and hyphens, up to 40, not already used; TrueCtrl suggests a free one), required fields, number ranges, text length and allowed characters are checked as you type, and TrueCtrl warns when a port is already used by another app. Pick another version from **Version** if you need one.
- **Install as a job**: installing starts TrueNAS's install job and opens **Jobs**, where it shows with live progress (and can be stopped). Errors TrueNAS finds in the settings straight away are shown on the form instead.
- **Uninstall apps**: **Uninstall** in an installed app's sheet removes its containers and images. **Also delete its ix-volumes** (off by default) deletes the data TrueNAS created for the app too; with it on you type the app's name to confirm. Host paths are never touched.

### Changed

- **Apps with no apps**: the empty Apps screen offers **Browse the app catalog**.
- **Roles**: browsing the catalog needs `CATALOG_READ` (included in `READONLY_ADMIN` and `APPS_READ`); installing and uninstalling need `APPS_WRITE`. Read-only mode blocks installing and uninstalling, and screens hide what your sign-in can't do.

### Security

- **Install forms with passwords** (any field TrueNAS marks as private) are kept out of screenshots, screen recordings and the recent-apps view, whatever **Hide in screenshots** says, and the values you type are never saved on the phone.

## v0.13.0 (2026-10-25)

### New

- **Create SMB shares**: on the Sharing tab, **New SMB share** below the SMB shares. Pick a dataset (its mount point becomes the path, and its name the share name until you type your own) or type a path under /mnt/, then set the name, an optional description, the purpose (the purposes your TrueNAS offers, such as Default share, Multi-protocol, Time Machine or Private datasets), and whether the share is enabled, read-only, shown in the share list, uses access based share enumeration and allows guests. The name is checked the way TrueNAS checks it (up to 80 characters, no `\ / [ ] : | < > + = ; , * ? " %`, not global, printers or homes) before you can save.
- **Create NFS shares**: **New NFS share** below the NFS shares, with the path or dataset, description, enabled and read-only, the allowed networks (CIDR, like 192.168.0.0/24) and hosts or IP addresses (one per line, up to 42 of each; both empty allows every client), map root user and group or map all user and group (TrueCtrl stops you from setting both), and the security types (SYS, KRB5, KRB5I, KRB5P; none set uses TrueNAS's default).
- **Edit shares**: tap an SMB or NFS share to open all its settings and save changes. Settings TrueCtrl doesn't show (such as an SMB share's audit settings or its purpose options like a Time Machine quota) are kept as they are; changing an SMB share's purpose on TrueNAS 25.10 starts that purpose from its defaults.
- **Delete shares**: **Delete share** at the bottom of a share's page, after a confirmation. Only the share is removed: the dataset and its files stay. Connected SMB clients are disconnected, and NFS clients lose the export.
- **Service check and start**: a share's page shows whether the SMB or NFS service is running and starts on boot. When it isn't, there's a button to start it and set it to start on boot, and after creating or saving an enabled share TrueCtrl asks whether to do that, so a new share works straight away and after a restart.
- **Permission hint**: SMB shares explain that who may read and write is set by the dataset's permissions (ACL) in the TrueNAS web UI, not by the share.

### Changed

- **Shares open on tap**: tapping a share opens its page (read-only when your sign-in can't change shares or read-only mode is on); the switch on the row still turns it on and off.
- **TrueNAS 25.04 and 25.10**: TrueCtrl sends each version's own share fields (25.10 renamed read-only and access based share enumeration and moved guest access into the purpose options; guest access is only offered for the Legacy share purpose there). On 25.04 the purpose list includes **No presets**, and the page notes that other purposes set some options themselves.
- **Roles**: creating, editing and deleting shares need `SHARING_SMB_WRITE` or `SHARING_NFS_WRITE`; starting the service from a share's page needs `SERVICE_READ` and `SERVICE_WRITE`. Without them the actions are hidden. Read-only mode blocks them all.

### Removed

- An unused placeholder screen left over from early versions (no visible change).

## v0.12.0 (2026-10-25)

### New

- **Light mode that follows the device theme**: TrueCtrl now switches between dark and light by itself, following your phone's dark theme setting (and its schedule, if you use one). It changes straight away when the phone does, without restarting the app or losing what's on screen. There is no in-app theme choice and still no wallpaper colours: the phone's setting decides.
- **Signal Light**: an off-white background (#F5F5F1) with white cards edged by a thin warm-grey border, near-black text and grey secondary text. Hero cards, main buttons, the selected tab, switches that are on and the filled PIN cells keep the same violet fill (#B48CFF) with dark content as in dark mode.
- **Readable accent text in light mode**: violet text and icons on light backgrounds (the slash in TRUE/CTRL, healthy statuses like ONLINE, links and text buttons, check marks, the focused text field border, the fingerprint key on the lock screen, the first chart line) use a deeper violet (#6A3BDB), because the bright violet is too pale on white. In dark mode they stay #B48CFF.

### Changed

- **Status and navigation bars** match the background in both modes: dark icons on the light background, light icons in dark mode. They switch along with the theme.
- **Every screen works in both modes**: Overview (headline, CPU card, memory and storage cards, trend lines, attention list, pools), Storage, Protection, Sharing, System, every detail screen, You, Settings, Notifications, server setup and editing, dialogs, bottom sheets, banners and the app lock.
- **Light-mode details**: switches that are off are light grey with a grey knob; progress and usage bars run on a light grey track with a near-black fill (violet for the main figure); errors are a deeper red (#D93636) and warnings a darker amber so they read on white; the floating bottom bar is white at 92 % with a grey border; lock screen keys are white with a thin border and empty PIN cells have a grey outline.
- **Charts** draw their first line in the readable accent shade for the current mode and their second line in the text colour, so both lines stay visible on light and dark cards.
- **Widgets** (pools and alerts) now follow the phone's dark / light setting too: white with dark text in light mode, dark grey with light text in dark mode, with health colours to match. They switch by themselves when the phone does.
- **Notifications** show TrueCtrl's violet as their accent colour (the deeper shade in light mode).
- **The app's start-up background** matches the theme, so there's no dark flash when you open it in light mode.

### Not changed

- **The shell stays dark in both modes**, like a terminal: it's full screen with its own dark background and keyboard bar.

## v0.11.0 (2026-10-25)

TrueCtrl gets **Ctrl / Signal**, the new look shared by every VKNXWorks Ctrl app: near-black, high contrast, one violet accent. This is a visual update only: every screen, action, setting, notification and the app lock work exactly as before.

### Changed

- **Dark only, new colours**: a near-black background (#08080A) with dark grey cards (#141417) edged by a thin border, off-white text and a single violet accent (#B48CFF) for everything active or selected. Errors are a soft red, warnings stay amber. The status and navigation bars are the same colour as the app, with light icons, edge to edge.
- **New fonts, bundled in the app**: Space Grotesk for all text and headings, and JetBrains Mono for numbers, readouts, section labels and the wordmark. Both are under the SIL Open Font License 1.1 and their licences ship with the app (`assets/licenses/`). They replace Manrope, which has been removed. Nothing is downloaded at run time.
- **New top bar**: the main tabs show a **TRUE/CTRL** wordmark (the slash in violet) on the left and your profile picture on the right, then the tab's name as a large headline. The profile picture is now a rounded square with the server's initial and a small violet badge while TrueCtrl is connected. Tapping it still opens **You**, the only way into Settings.
- **Pushed screens** (pool, dataset, disk, snapshots, apps, jobs, updates, network, alerts, servers, settings, notifications) get a square back button and the title next to it, with no coloured bar behind them.
- **Overview redesigned** like the other Ctrl apps: the server's hostname as a big headline with its state (online or offline), TrueNAS version and uptime; a violet **CPU load** card with the current load as a big number and the last two minutes as bars; **Memory** and **Storage** cards with used / total and a bar (storage adds up all pools; tap it to open Storage); a card with the CPU, memory and network trend lines plus ARC and CPU temperature. Below that come **Needs attention**, then **Pools** as a plain list (used percentage, name, usage, health status in mono with a square dot, usage bar), and the alerts line.
- **New bottom bar**: a floating dark bar with rounded corners and a thin border. The selected tab is a violet block with its icon and name; the other tabs show their icon only (TalkBack still reads their names). On tablets and in landscape the side rail uses the same colours.
- **Switches**: a new rounded-square switch (violet when on, grey when off) everywhere: settings, notifications, read-only mode, snapshot and scrub tasks, shares and services. TalkBack still announces them as switches.
- **Cards and lists**: every grouped list sits in a dark card with 22dp corners and a thin border, rows are separated by hairlines, and section headings are small upper-case mono labels. Status dots are now small squares.
- **Buttons, fields, dialogs and sheets**: main buttons are violet with dark text; secondary buttons are dark with a border; text fields are dark with a border that turns violet while you type; dialogs and bottom sheets are dark with 26dp corners and a thin border; tab switches (Pools / Datasets / Disks, Shares / Services, API key / Password) use violet for the selected part. Progress bars are thinner and flat.
- **Icons**: outlined icons everywhere, at a consistent size.
- **App lock**: a violet rounded-square lock badge, "VKNXWORKS · CTRL" and **Locked** in large type, square PIN cells (violet when filled), and a keypad of large rounded keys in JetBrains Mono. When fingerprint unlock is on, the fingerprint key sits on the keypad (bottom left, outlined in violet) next to 0 and delete. The PIN, fingerprint, lockout and "Forgot PIN?" work exactly as before.
- **You page**: a close button and a "YOU" label at the top, a large violet avatar with the server's name, address, TrueNAS version and sign-in, then your servers, read-only mode, what your sign-in may do, Settings and About. **Support TrueCtrl** is now a violet button at the bottom (it still opens GitHub Sponsors in your browser), followed by "GOOGLE-FREE · TELEMETRY-FREE · ARM64" and the version.
- **Shell and app logs** use the same near-black background, and the terminal cursor is violet.
- **Charts**: the two chart series are now violet and off-white (always with a key, never told apart by colour alone).
- **Widgets** use the same dark colours as the app instead of following the wallpaper, and the Quick Settings tile is unchanged.

### Removed

- **Theme** and **Use wallpaper colours** are gone from **Settings > Appearance** (the whole Appearance group is gone): Ctrl / Signal is dark only. Your old choice is kept in storage but no longer changes anything; if you used Light or Follow system, TrueCtrl is now dark.
- The frosted-glass blur behind the old tab bar (and the haze library it needed) is gone; the new bar is a solid translucent dark surface.

## v0.10.10 (2026-10-22)

### Fixed

- **TrueCtrl now really asks to show notifications**: on Android 13 and later an app can only show notifications after you allow it, and TrueCtrl only asked when you turned **Check in the background** or **Push from TrueNAS** on. If that question was missed or answered with no, checks and push messages kept arriving but every alert (TrueNAS alerts, pools, disks and SMART, the server going offline, updates) was silently dropped. With background checks or push on, TrueCtrl now asks once by itself as soon as it's unlocked, and never again after that, so it doesn't nag on every start.
- **Allow notifications always does something**: once you'd said no twice, Android stops showing its question, and the **Allow notifications** button on the Notifications screen did nothing at all. It now opens TrueCtrl's notification settings in Android when the question can't be shown any more (and when notifications are turned off there), and the app lock doesn't lock you out when you come back.

### Changed

- **Notification switches show the truth**: while notifications are blocked, **Check in the background**, **Push from TrueNAS** and the event switches show as off, because nothing can reach you, and the red banner at the top explains why. The push address and the TrueNAS set-up and test buttons are hidden until notifications are allowed. Turning any of the switches on asks for the permission (or opens Android's settings when it can't ask any more). As soon as you allow notifications, the switches show your saved choices again; you don't have to set anything twice.
- **Settings shows when notifications are blocked**: the **Notifications** row in Settings reads "Notifications are blocked: tap to allow them" while background checks or push are on but TrueCtrl can't show notifications.

## v0.10.9 (2026-10-21)

### Fixed

- **Fingerprint unlock works again after you leave the app.** Once you'd left TrueCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while the app was still coming back on screen, and the phone dropped it without answering, which left TrueCtrl waiting for an answer that never came. Now the prompt only opens once TrueCtrl is fully back on screen, a prompt that never answered can't block the next one, and the lock screen offers your fingerprint again every time you come back to it, not just the first time after it locked. The same applies to the one-time check with your phone's screen lock for people updating from the old app lock.

## v0.10.8 (2026-10-21)

### Security

- **Only web links from the server are opened**: the **Open** links of an app on the Apps screen and the **Release notes** link on the Updates screen open whatever address TrueNAS sends. TrueCtrl now only shows and opens them when they're ordinary `http://` or `https://` web addresses, so an address of another kind can't make the phone open some other app or file.
- **Your sign-ins are never saved without the app lock's seal**: if TrueCtrl had to save a server's API key or password while it was locked (with the app lock on and background checks off), it saved them encrypted with the Android Keystore only, because the PIN's key wasn't in memory. It now keeps what's stored instead and saves new sign-ins only while unlocked, like ProxCtrl.

## v0.10.7 (2026-10-21)

### Fixed

- **Clear message when a certificate can't be read**: when you add a server with a self-signed or changed certificate and the app can't fetch that certificate to show you, it now says either that it can't reach the server (check the address and network) or that it couldn't read the certificate the server presents. Before, it showed the phone's raw technical error text, or just the server's address.

## v0.10.6 (2026-10-21)

### Changed

- **The page behind your profile picture is now called You**, the same name as in every Ctrl app (before: "Account"). It still holds your servers, read-only mode, what your sign-in may do, **Settings** and **About**, and the profile picture at the top right of every tab is still the only way into Settings. Screen readers now announce the profile picture as "You" instead of "Account and settings".
- **README**: Getting started now says what's behind the profile picture, and the app lock and Support sections say to tap your profile picture.

## v0.10.5 (2026-10-21)

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in **Settings > Privacy and security**, both off by default. **Hide in screenshots** makes screenshots and screen recordings show a blank screen (the recent-apps view too). **Hide in recent apps** only shows a blank card in the recent-apps view, so screenshots still work. They replace the single "Hide in screenshots and recent apps" switch from 0.10.4: if you had turned that on, both new switches are on after the update, so nothing changes for you.
- **The recent-apps preview is no longer always blank.** Before, TrueCtrl always showed a blank card in recent apps; now it only does with **Hide in recent apps** on, or while the app lock is on (a preview would otherwise show your server without the PIN). Turn on **Hide in recent apps** to keep the old behaviour.
- The lock and PIN screens, the shell and every screen where you type an API key, password, one-time password or passphrase are still always kept out of screenshots and recordings, whatever the switches say.

## v0.10.4 (2026-10-21)

Settings now follow the same layout as the other Ctrl apps, with a new option to keep TrueCtrl out of screenshots.

### New

- **Hide in screenshots and recent apps** (**Settings > Privacy and security**). When it's on, screenshots, screen recordings and casting show a blank screen instead of TrueCtrl. It's off by default and works with or without the app lock. The recent-apps preview is blank either way, as before.

### Changed

- **Settings are in the same order as in every Ctrl app:** Appearance first, then Notifications, then **Privacy and security** (renamed from Security: app lock, change app PIN, fingerprint unlock, lock again and the new screenshot setting), then Warnings.
- **"Dynamic colour" is now called "Use wallpaper colours"**, the same name as in the other Ctrl apps. It works as before.
- **The lock screen after updating from the old app lock** looks like the PIN screen and the other Ctrl apps: the same lock badge, and a full-width **Unlock** button.

### Security

- **The lock screen and every PIN screen are always kept out of screenshots and screen recordings**, so a recording can't show the PIN being typed.
- **Screens where you type secrets stay protected when you move between them.** Leaving one screen that blocks screenshots (sign-in, a dataset passphrase, the shell) while another is still open no longer lifts the protection early.

## v0.10.3 (2026-10-21)

### Security

- **Trips out of the app no longer skip the lock if you stay away.** Opening a link, ProxCtrl, ntfy or Android settings still don't count as leaving the app, but if you don't come back within 5 minutes (or your "Lock again" time, if that's longer), TrueCtrl locks anyway. Before, such a trip never locked, however long you were gone.

## v0.10.2 (2026-10-21)

The app lock now works the same way in every Ctrl app, using the strongest of the options compared.

### Changed

- **The app lock has its own PIN**, separate from your phone's screen lock. It needs at least 6 digits, and very obvious ones (like 111111 or 123456) are refused. Someone who knows or has seen your phone's PIN can't open TrueCtrl with it
- **Updating with the app lock already on**: the first time you open TrueCtrl, unlock once more with your fingerprint, face or screen lock as before, then choose your app PIN. This step can't be skipped. If your phone no longer has a screen lock, TrueCtrl goes straight to choosing the PIN
- **Optional fingerprint unlock** (Settings › Security › Unlock with fingerprint). It only accepts strong biometrics such as the fingerprint sensor, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is still needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock
- **Choose when the lock asks again** (Settings › Security › Lock again): as soon as you leave the app (the default, and how TrueCtrl always worked), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts
- **Opening a link, ProxCtrl, ntfy or Android's settings from TrueCtrl no longer counts as leaving the app**, so you don't have to unlock again when you come back from them. Going to the home screen or another app yourself still does
- **Change app PIN** is in Settings › Security and asks for your current PIN first. Turning the app lock off also asks for the PIN
- **The screen you were on stays as it was** behind the lock screen, so a half-filled form is still there after unlocking. Screen readers can't read it while locked

### Security

- **Your saved API keys and passwords are encrypted with your PIN while TrueCtrl is locked.** The key that decrypts them only exists in memory while the app is unlocked and is wiped the moment it locks, and the connection to TrueNAS is closed until you unlock. A locked app, or a copy of its files, can't use your sign-in
- **Exception, so notifications keep working**: background checks (and checks started by a push from TrueNAS) have to sign in while the app is locked. While either is turned on under Settings › Notifications, your API keys and passwords stay encrypted with the Android Keystore only, as before; Settings › Security says so. Turn both off and they are sealed with your PIN again the next time you unlock
- **The PIN can't be guessed off the phone.** It's never stored: it's stretched with 600,000 rounds of PBKDF2 and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying TrueCtrl's files to a computer isn't enough to try PINs there
- **Wrong PINs lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again with your PIN
- **Forgot your PIN?** The lock screen offers to remove every server with its sign-in, and the cached data, check results and notifications on the phone. Because the PIN encrypts your sign-ins, there's no way around it. Nothing changes on your TrueNAS

## v0.10.1 (2026-10-20)

### Changed

- **64-bit ARM phones only.** TrueCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## v0.10.0 (2026-10-20)

### Changed

- **Push notifications through ntfy only.** TrueNAS alerts are now always pushed through the [ntfy](https://f-droid.org/packages/io.heckel.ntfy/) app; other push apps can no longer be picked, and the "Choose a push app" list is gone. If you already used ntfy, nothing changes for you: TrueCtrl keeps the same push address, so the TrueCtrl alert service on TrueNAS keeps working. If you used another push app, TrueCtrl cancels its registration there when you update and switches to ntfy if it's installed. Your push address then changes, so tap **Set up on TrueNAS** again under Settings › Notifications (or paste the new address into the alert service yourself). Until ntfy is installed, push is off. The background checks keep running either way, as before
- **"Install ntfy" button**: when push is on but ntfy isn't on your phone, the notification settings say so and offer an Install ntfy button that opens ntfy on F-Droid. The screen checks again when you come back to it, and TrueCtrl then gets its push address from ntfy straight away
- **"ntfy temporarily unavailable"** is shown above the push address when ntfy reports that your ntfy server can't be reached for now. The address stays the same and alerts arrive again once the server is back
- TrueCtrl now handles push messages itself instead of through a separate push library, which makes the app smaller. TrueNAS alerts look exactly as before

### Security

- TrueCtrl only takes push messages from the ntfy app: on Android 14 and newer, a push that Android reports as sent by any other app is ignored, on top of the secret token every push must carry

### Privacy

- **Google-free and de-Googled**: nothing Google-related is left in TrueCtrl. The push library and the parts it brought along are gone, including its built-in hooks for Google's push service (never used by TrueCtrl) and the crypto library it needed, and the last mentions of Google are removed from the app's texts and setup notes, such as "Neither uses Google services" on the Notifications screen. TrueCtrl still has no Google Play services, Firebase or other Google services, never contacts Google, and works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps)
- **README**: a "Google-free and de-Googled" statement, and the push setup steps now describe ntfy as the only push app, with the background checks as a fallback

## v0.9.2 (2026-10-20)

### Privacy

- **No more usage stats: TrueCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting in Settings and the one-time question after adding your first server. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. TrueCtrl now only talks to your own TrueNAS servers

### Changed

- The **Settings** row on your account page now reads "Appearance, notifications, warnings and app lock"
- **README**: a Screenshots section (screenshots are coming soon), a new Privacy section and a "Telemetry-free" badge, and a link preview image (`.github/assets/social-preview.png`) with TrueCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere

## v0.9.1 (2026-10-19)

### Changed

- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of the Account page (tap the profile picture on any tab)
- New **Report a bug** row in About opens TrueCtrl's GitHub issues, where you can report a problem or suggest an idea
- The "Source code and issues" row is now just **Source code**, since bugs have their own row

## v0.9.0 (2026-10-19)

Widgets, a Quick Settings tile and an app lock. With this version every planned feature is in the app.

### New

- **TrueNAS pools widget**: the selected server, whether anything needs attention ("All good", "2 things need attention, 1 critical"), and up to four pools with their health and a usage bar that turns yellow and red at your pool warning level. It follows your wallpaper colours in light and dark mode
- **TrueNAS alerts widget**: the number of active TrueNAS alerts, yellow when there are any and red when one is critical
- **Quick Settings tile**: the selected server and whether anything needs attention; it's highlighted when something does. Tap it to open TrueCtrl
- Widgets and the tile update every time TrueCtrl reads the server and after every background check. When a server can't be reached they show when it was last seen
- **App lock** under Settings › Security: TrueCtrl asks for your fingerprint, face or the phone's screen lock when it opens and every time it comes back from the background. Notifications, widgets and the tile keep working while it's locked

### Changed

- The README now describes every feature, the TrueNAS roles each action needs, setting up push notifications with ntfy, and the widgets

## v0.8.0 (2026-10-19)

System: apps, jobs, updates, network, power and the TrueNAS shell.

### New

- **System tab** replaces the placeholder. It shows the server (hostname, TrueNAS version, uptime, CPU, cores and memory) and links to everything below, each with a one-line status
- **Apps**: every installed app with its state, version, available upgrade and image updates. Crashed apps show in red
  - Tap an app to **open its web UI**, **start**, **stop**, **redeploy** (pull newer images and restart) or **upgrade** it. Stopping, redeploying and upgrading ask first; a spinner shows while TrueNAS works on it
  - **Live logs** for each container of an app, following new lines as they arrive (last 500 lines to start with; the text can be selected and copied). Stop following to scroll back
- **Jobs**: what TrueNAS is doing and has done recently, with live progress bars and the error when a job failed. Running jobs that allow it can be **stopped**
- **Updates**: the installed version, whether a newer one is available for your update profile, release notes, and download progress
  - **Install update** (with the System Update Write role): type the server's hostname to confirm, and choose whether TrueNAS reboots automatically once it's installed. TrueCtrl uses `update.run` on 25.10 and newer and `update.update` on 25.04
- **Network**: each interface with link state, type, speed, MTU, addresses (and whether they come from DHCP) and live download and upload rates
- **Shell**: the TrueNAS command line, full screen, with an extra-keys bar (Esc, Tab, Ctrl, Alt, arrows, Home/End, PgUp/PgDn, Del, paste), bigger and smaller text, and rotation. Only shown when your TrueNAS user has the web shell privilege and read-only mode is off
- **Power**: **reboot** and **shut down** (Full Admin only). Both ask you to type the hostname; the shutdown dialog says how to start the server again
- **Proxmox VM**: if your TrueNAS runs as a Proxmox VM, enter its VM ID under System › Power. TrueCtrl then shows **Open in ProxCtrl** (when ProxCtrl is installed), which opens that VM in ProxCtrl, for example to start it again after a shutdown

### Security

- The shell signs in with a one-minute token instead of your API key or password, goes through the same certificate pin as the rest of the app, and blocks screenshots and screen recording while it's open. Its page only loads files bundled with the app and can't reach the network itself
- Switching on read-only mode closes an open shell
- TrueCtrl asks Android only whether ProxCtrl is installed; it can't see your other apps

## v0.7.0 (2026-10-19)

Sharing: your SMB and NFS shares and the services behind them.

### New

- **Sharing tab** replaces the placeholder, with **Shares** and **Services**
- **SMB shares** with name, path, comment, special purpose (Time Machine, multiprotocol, time-locked and others), read-only and locked state. **NFS shares** with path, comment and the networks and hosts allowed
- **Turn a share on or off** with its switch (needs the SMB or NFS sharing write role). Turning a share off asks first; its settings and data stay as they are
- A note under the shares when the SMB or NFS service isn't running, so you know why clients can't connect
- **SMB connections** on TrueNAS 25.04: who is connected and from which machine (TrueNAS 25.10 no longer offers this to apps)
- **Services**: every TrueNAS service with whether it's running and whether it starts on boot. Services set to start on boot that aren't running are shown in yellow
  - The switch sets **start on boot**
  - Tap a service to **start**, **stop** or **restart** it. Stopping and restarting ask first and say what it does to connected clients. TrueCtrl uses the right method for your TrueNAS version and shows TrueNAS's error when a service doesn't come up

### Changed

- Tapping a stopped service on the Overview's attention list opens the Sharing tab, where you can start it

## v0.6.0 (2026-10-19)

Protection and datasets: see whether your data is protected, run backup tasks, manage snapshots and work with datasets from the app.

### New

- **Protection tab** replaces the placeholder, with a group for each kind of task:
  - **Periodic snapshots**: dataset, schedule in words ("Every day at 00:00"), how long snapshots are kept, the last run and the next run. A switch turns a task on or off, and tapping a task takes its snapshot now
  - **Replication**: source and target, the last run (with progress while it runs) and TrueNAS's error when it failed. Tap to run it now
  - **Cloud sync** and **Rsync**: path and remote, last run, next run. Tap to run now; tap a running cloud sync to stop it
  - **Scrub schedules** per pool, with their threshold and a switch to turn them on or off
  - Failed tasks show in red with an error icon; every run is confirmed before it starts
- **Last success age**: TrueNAS only keeps a task's latest run, so TrueCtrl remembers when each replication, cloud sync and rsync task last succeeded and shows it when the latest run failed or the success is getting old
- **Stale backup warning**: a backup task whose last success is older than your limit turns yellow on the Protection tab and shows on the Overview's attention list. Set the limit (1 to 30 days, 7 by default) under Settings › Warnings
- **Snapshots** (from the Protection tab or a dataset), newest first, with when each was taken and the space it uses:
  - **Take snapshot** with a name of your choice (a dated "manual-…" name is filled in), optionally including child datasets
  - **Delete** one, or touch and hold to select several and delete them in one go. Deleting five or more asks you to type the dataset's name. Held snapshots are marked and can't be selected
  - **Roll back**: always asks you to type the dataset's name, and warns how many newer snapshots will be destroyed with it
  - **Clone** into a new dataset in the same pool
  - **Copy name**
- **Datasets** in the Storage tab, next to Pools and Disks: every dataset and zvol as a tree per pool, with space used, free space, quota and lock state
- **Dataset page** with type, used and available space, quota, reservation, compression and ratio, record size, mount point, encryption and comments, plus its child datasets:
  - **Edit quota and comments** (quota in GiB; 0 or empty for none)
  - **Add dataset** inside it with the TrueNAS presets: Generic, SMB, NFS, Multiprotocol or Apps
  - **Lock** an encrypted dataset (type its path to confirm)
  - **Unlock** a passphrase-encrypted dataset
  - **Delete** a dataset after a preview of what goes with it: child datasets, the number of snapshots, the shares, tasks and apps using it, and processes with files open on it. You type the full path to confirm

### Security

- The unlock passphrase is typed in a dialog that's blocked from screenshots and screen recording, is never saved (not even across a screen rotation), and is wiped from memory once it's sent to TrueNAS
- Every action checks your TrueNAS roles and is hidden when your user doesn't have them or the server is in read-only mode. On TrueNAS 25.04, rolling back and cloning snapshots need a Full Admin user, as TrueNAS requires
- Snapshot, task and dataset methods are picked for your TrueNAS version (`zfs.snapshot` on 25.04, `pool.snapshot` from 25.10)

## v0.5.0 (2026-10-19)

Notifications: TrueCtrl can now tell you when something on your TrueNAS needs attention, without Google services.

### New

- **Notifications page** under Settings › Notifications
- **Background checks** every 15, 30, 60 or 120 minutes (only with a network connection). Each check opens its own short, read-only connection to every saved server and notifies about:
  - New TrueNAS alerts at the level you choose (only errors, warnings and worse, or everything)
  - Disk health: S.M.A.R.T. errors, failed self-tests and disks running too hot
  - A pool that isn't healthy, and a pool passing your usage warning level
  - Scrubs that found errors
  - Failed replication, periodic snapshot, cloud sync and rsync tasks, once per failed run, with TrueNAS's error
  - Apps that crashed
  - A new TrueNAS version, once per version
  - A server that can't be reached in two checks in a row, or whose sign-in stopped working
- Conditions like an unhealthy pool are notified when they start and the notification is removed when they're over. A TrueNAS alert that's cleared or dismissed takes its notification with it
- The first check of a server only remembers what's already there, so adding a server doesn't flood your phone with old alerts
- **Check now** runs a check straight away, and each server shows when it was last checked and whether that worked
- **Push from TrueNAS** through UnifiedPush, for example your own ntfy: every TrueNAS alert arrives within seconds
  - TrueCtrl registers with your push app and shows the push address (tap to copy; it's marked as sensitive so it doesn't show in clipboard previews)
  - **Set up on TrueNAS**: with the Alert Write role, TrueCtrl adds a "TrueCtrl" alert service on your TrueNAS for you (type Slack, pointed at the push address, at your chosen alert level), or updates it if it's already there. **Send a test alert** checks the whole path
  - Without that role, the page shows the steps to add it in the TrueNAS web UI yourself
  - While push is on, the background check doesn't notify about TrueNAS alerts a second time
- **Per-event switches** for each kind of notification
- **Notification channels** for critical problems, warnings, updates and info, and alerts pushed by TrueNAS, so you can pick the sound and importance of each in Android's settings
- **Battery** section that says whether battery optimisation can delay checks, with a button to TrueCtrl's app info and how to allow background activity on ColorOS

### Security

- Notifications on a locked phone only say "New alert from your TrueNAS"; pool, disk, app and server names show once you unlock
- Background checks never change anything on TrueNAS, whatever read-only mode is set to

### Changed

- **Google-free**: the built-in WebView (used by the web shell that's coming) doesn't send page addresses to Google Safe Browsing or usage data to Google

## v0.4.1 (2026-10-19)

TrueCtrl is now completely Google-free. Nothing changes in how you use it.

### Privacy

- **Emoji no longer make TrueCtrl ask Google for a font.** A standard Android library inside the app asked Google Play services for a downloadable emoji font every time TrueCtrl started, which could make Google Play services fetch that font from Google. This lookup is now switched off: emoji are drawn with your phone's own emoji font. On phones without Google Play services nothing changes; on other phones, emoji can look slightly different if the phone's built-in emoji font is older.
- **Checked: TrueCtrl is Google-free.** It contains no Google Play services, Firebase, ML Kit, Google Cast or Play Core, and it doesn't load fonts or anything else from Google's servers. It also never switches server addresses by itself: it always uses the address you set up, and only you can change it.

### Changed

- **README: new Google-free line** under Requirements: works without Google Play services, contains no Google libraries that contact Google, and draws emoji with your phone's own emoji font.
- **README brought up to date with 0.4.0.** Datasets and zvols, the Protection, Sharing and System tabs, notifications and the home screen widgets and Quick Settings tile aren't in the app yet, so they moved from the feature list to a new **Planned** section, and the ntfy push setup steps were taken out until notifications arrive. The feature list now describes what's there: the Overview, live alerts, pools and scrubs, disks with temperatures, graphs and SMART health, several servers, the offline view, and the blank recent-apps preview and encrypted API keys and passwords. The roles table now lists only the roles the app uses today (`READONLY_ADMIN`, `POOL_WRITE`, `ALERT_LIST_WRITE`, and Full Admin for SMART self-tests on 25.04), with the others in a separate table for planned features. There's a new **Getting started** section, the CtrlF-Droid badge and link in Install, and a line saying TrueCtrl only connects to your own TrueNAS besides the opt-in stats. No change to the app itself

## v0.4.0 (2026-10-19)

The Storage tab now shows your pools and disks, and you can start, pause and stop scrubs from your phone.

### New

- **Pools and Disks** in the Storage tab, switched with the buttons at the top. Datasets join this tab in a later version
- **Pool list** with each pool's health, a usage bar (yellow from your warning level, red when critical), used, total and free space, its layout (like "2 × MIRROR"), the number of disks, and a running scrub or resilver
- **Pool page** with:
  - Status and health, with TrueNAS's explanation when a pool isn't healthy
  - Space used, fragmentation and the compression ratio
  - A note when newer ZFS features are available for the pool (upgrading stays in the TrueNAS web UI, because it can't be undone)
  - The layout: data, metadata (special), dedup, log, cache and spare vdevs, each with its state and the disks inside it, with read, write and checksum errors per disk. Tap a disk to open it
- **Scrubs** on the pool page:
  - The last scrub: when it finished, how long it took and whether it found errors
  - When the next scheduled scrub runs, worked out from the pool's scrub schedule and its threshold (TrueNAS skips scheduled scrubs until the last one is old enough)
  - **Start**, **Pause**, **Resume** and **Stop** a scrub, each after a confirmation that explains what happens. Needs the Pool Write role and read-only mode off
  - Live progress while a scrub or resilver runs: percentage, a progress bar, when it started, roughly how long is left and any errors found
- **Disk list** with name, model, type (HDD or SSD, with rpm), size, which pool it's in, and its temperature (yellow from 50 °C, red from 60 °C)
- **Disk page** with:
  - Model, size and type, and the serial number, which is shortened until you tap Show
  - The pool it belongs to (tap to open it)
  - The temperature now, and the lowest, average and highest over the last 7 days
  - **Graphs** of temperature and read/write speed over the last hour, day, week or month. Touch and drag a graph to see the values at any moment
  - **S.M.A.R.T.**:
    - On TrueNAS 25.10 and newer, which no longer report S.M.A.R.T. details through their API, any S.M.A.R.T. alert TrueNAS raised for the disk is listed instead
    - On TrueNAS 25.04: self-test history with results, power-on hours, the disk's S.M.A.R.T. attributes, and running a short or long self-test (Full Admin only, as TrueNAS 25.04 requires)
- **Pull to refresh** on all storage screens; the lists refresh every 30 seconds while open
- **Works offline**: the last pools and disks are kept on the phone and shown, marked as stale, when TrueNAS can't be reached

### Security

- Starting, pausing and stopping scrubs and running S.M.A.R.T. tests are blocked in read-only mode, both in the app and before anything is sent to TrueNAS

## v0.3.0 (2026-10-19)

The Overview tab now shows your TrueNAS at a glance: what needs attention, live system graphs and your pools. Alerts get their own screen.

### New

- **Needs attention** list at the top of the Overview, most serious first, collapsed to five items with "Show all". It lists:
  - Active TrueNAS alerts by severity. Warnings and errors are shown one by one; extra info alerts are folded into one line. SMART failures, disk temperatures and quota warnings come in this way
  - Pools that aren't online or healthy
  - Pools above your usage warning (80 % by default, under Settings › Warnings); critical from 95 % or 10 points above your level
  - Scrubs that found errors, and scrubs that are overdue (no finished scrub within the schedule's threshold plus a week)
  - Failed replication, periodic snapshot, cloud sync and rsync tasks, with TrueNAS's error
  - Services set to start on boot that aren't running
  - Apps that crashed
  - A pending reboot, with the reasons TrueNAS gives
  - An available TrueNAS update
- Tapping an item opens where it can be dealt with: alerts open the Alerts screen, the rest open the matching tab
- **System card** with hostname, uptime, TrueNAS version, CPU model and thread count, RAM in use, ZFS ARC size and hit rate, and CPU temperature when TrueNAS reports it
- **Live graphs** for CPU, memory and network over the last 2 minutes, updated every 2 seconds while the Overview is on screen and stopped when you leave it
- **Pools** with a usage bar (yellow from your warning level, red when critical), used, total and free space, and a running scrub or resilver with its progress. Tap to go to Storage
- **Alerts screen** with every alert, active ones first. Tap one for the full text and its time. Dismiss it, or restore a dismissed one, when your user has the Alert List Write role and read-only mode is off
- **Alerts update live**: new, changed and cleared alerts appear without refreshing
- **Pull to refresh** on the Overview and Alerts, and the Overview refreshes every 30 seconds while it's open
- **Works offline**: the last Overview is kept on the phone, so it shows right away when you open the app and stays visible, marked as stale with the reason, when TrueNAS can't be reached

### Changed

- The Overview reads only what your user may see and what your TrueNAS version offers. On TrueNAS 25.04 the update check asks the update server, so it runs once per connection and then every 6 hours; on 25.10 and newer it uses TrueNAS's own background check

## v0.2.3 (2026-10-19)

A security and privacy check-up: read-only mode is now enforced for every request, sign-in screens are kept out of screenshots, and the connection to TrueNAS is locked to HTTPS even more strictly.

### Security

- **Read-only mode now blocks changes, not just hides them.** Until now read-only mode hid the buttons that change things. Now every request TrueCtrl sends to your TrueNAS also goes through one check first: while read-only mode is on, only requests that read something (lists, details, settings, status) are sent, and anything else is stopped on the phone with a "Read-only mode is on" message. It works the moment you flip the switch, without reconnecting, and if TrueCtrl isn't sure whether read-only mode is on, it assumes it is
- **No screenshots of sign-in screens.** The add-server and edit-server screens, where you type an API key, password or 6-digit two-factor code, can no longer be captured in screenshots or screen recordings, shown while casting your screen, or seen by other apps that record the screen. The two-factor code box is protected the same way
- **No previews in recent apps.** The recent-apps view now shows a blank card for TrueCtrl instead of a snapshot of your server, so pool, dataset and share names don't show when you switch apps
- **HTTPS only, with no way around it.** TrueNAS revokes an API key that's ever sent over plain HTTP, so TrueCtrl already only accepted https:// addresses. Now the connection itself also refuses anything that isn't HTTPS for the address check and a secure WebSocket (wss://) for signing in, even if a saved address were somehow changed. If that ever happens, TrueCtrl shows a clear message with a **Sign in again** button that opens the server so you can enter its address again, instead of trying to connect
- **Saved API key stays locked away while editing a server.** When you edit a server and leave the API key field empty to keep the current key, the saved key is no longer read out and held by the screen; it's only unlocked at the moment TrueCtrl signs in with it
- **Limits on what a server can send back.** The address check reads at most 64 KB of whatever answers (a reverse proxy page or a wrong address can't make TrueCtrl download a large file), and a connection that sends an absurdly large message (over 32 MB) is closed instead of being processed
- **Turning off usage stats drops anything waiting.** If you switch usage stats off, any stats not sent yet are thrown away right away and the session is forgotten. Nothing was ever sent after switching off before either, but now nothing is even kept

### Changed

- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx) and [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) (Bambu Lab printers through Bambuddy, and Spoolman spools). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates.
- **README describes only what's in the app.** The README's "Safe by design" line no longer mentions typed confirmations and a fingerprint lock, which aren't in TrueCtrl yet. It now lists read-only mode, certificate pinning and the screenshot blocking above.

## v0.2.2 (2026-10-19)

Optional anonymous usage stats, so it's clear which parts of TrueCtrl people use.

### New

- **Optional anonymous usage stats.** After you add your first server, TrueCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **Settings > Usage stats**
- **What's shared:** which tabs and screens you open (for example "Storage" or "Settings", never which pool, dataset, share or app), how a server was set up (API key or password, two-factor or not, pinned or trusted certificate, read-only mode on or off), your theme setting, the app version, Android version, phone model, language, and phone or tablet
- **What's never shared:** your server address, hostname or IP, username, API key or password, the names of pools, datasets, shares, apps or anything else on your TrueNAS, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Stats that can't be sent are dropped, never saved for later. Builds you make from source can't send stats at all, and the setting doesn't appear in them

### Security

- The usage stats use their own connection with your phone's normal certificate checks. A self-signed TrueNAS certificate you trusted is only ever accepted from that TrueNAS, never for the stats server, and the stats connection never carries your sign-in

### Changed

- The README has a new **Usage stats** section listing exactly what's collected

## v0.2.1 (2026-10-19)

Clearer errors when adding a server that TrueCtrl can't use.

### Fixed

- **TrueNAS 24.10 and older** were reported as "answered, but not like a TrueNAS server". Those versions send unknown addresses to the web UI instead of answering, and TrueCtrl now recognises that. It says the server runs a TrueNAS that only has the old REST API and needs updating to 25.04 or newer

### Changed

- **"Not like a TrueNAS server" errors now show what the server actually answered**, such as the HTTP status, where it redirected to, or the start of the page it sent. That makes a wrong address, a wrong port or a reverse proxy in the way easy to spot

## v0.2.0 (2026-10-19)

TrueCtrl now connects to your TrueNAS: add a server, sign in, and see exactly what your user is allowed to do. The tabs themselves are filled in from the next version on.

### New

- **Server setup** on first start: enter the address (like `192.168.0.10`, or `https://nas.example.com` behind a reverse proxy), an optional name, and how to sign in. TrueCtrl checks the address before sending anything secret, and gives a clear reason when something's wrong: unreachable, not a TrueNAS server, an older TrueNAS without the API TrueCtrl uses, a version older than 25.04, a rejected or expired API key, a wrong password or code, or an account that isn't allowed to sign in
- **Sign in with an API key** (recommended) for a TrueNAS user, or **with a username and password**, including the 6-digit two-factor code from your authenticator app
- **Self-signed certificates**: the first time, TrueCtrl shows the certificate's SHA-256 fingerprint (with how to check it on TrueNAS) and asks you to trust it. From then on it only accepts that exact certificate from that server, and warns you clearly if it ever changes. There is no "trust all certificates" option
- **What this sign-in can do**: after connecting, a list shows each kind of action (datasets, snapshots, scrubs, replication, cloud sync, shares, services, apps, alerts, updates, reboot and shutdown, shell) as allowed or not, with the TrueNAS role it needs. It's also on the account page
- **Read-only mode** per server, which hides every action that changes something. It's turned on automatically for a user that can only look
- **Several servers**: add, switch between, edit and remove servers from the account page (tap the profile picture, then Servers). Removing one deletes its saved API key or password from the phone
- **Live connection**: TrueCtrl keeps one secure connection to TrueNAS open while the app is on screen and closes it when you leave the app. If the connection drops (Wi-Fi changes, TrueNAS reboots, the reverse proxy is down), it reconnects on its own, waiting a little longer after each failed try
- **Connection problems** show as a banner on every tab with the reason and the one action that fixes it: Retry, Sign in again, or Check again for a certificate
- **Version detection**: TrueCtrl reads your TrueNAS version and what your user can call when it connects, so later features can use the right commands for 25.04, 25.10 and 26 and hide what your version doesn't have
- **Pool usage warning** setting (Settings › Warnings), 80 % by default, for the attention list that comes with the Overview

### Security

- API keys and passwords are encrypted with a key kept in the Android Keystore and never leave the phone; nothing is written to logs
- A password is only saved when it can sign in again on its own. With two-factor sign-in nothing is saved, and you're asked to sign in again when the session ends (an API key avoids this)
- TrueNAS is only reached over HTTPS and secure WebSockets, which TrueNAS requires for API keys; plain `http://` addresses are refused
- Redirects are never followed, so a sign-in can't be sent to another server

## v0.1.0 (2026-10-19)

The first build of TrueCtrl: the app's shell, ready for the features that follow. It doesn't connect to a TrueNAS server yet; server setup comes in the next version.

### New

- **Five tabs** in a floating glass bar at the bottom: Overview, Storage, Protection, Sharing and System. Each one says what it will show once a server is connected. On tablets, unfolded foldables and in landscape the tabs move to a side rail
- **Account page** opened by tapping the profile picture at the top right of any tab (there is no separate "You" tab), with links to Settings, GitHub Sponsors, the source code and the licence
- **Settings** for the theme (follow system, dark, light or pure black) and dynamic colour from your wallpaper
- **App icon** in the Ctrl style: a disk platter on a keycap, with a themed version for Android's themed icons

### Security

- Plain HTTP is switched off for the whole app; TrueNAS is only reached over HTTPS and secure WebSockets, which TrueNAS requires for API keys
- Nothing the app stores is included in Android backups or moved to a new phone
