# Changelog

All notable changes to yopa are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[semantic versioning](https://semver.org/).

## [Unreleased]

## [0.11.0] - 2027-01-02

### Changed

- Choose items (advanced mode): each topic is now a closed row that opens when tapped, so the list is short.
  The row shows how many of its items appear in the games.
- Spanish: the raincoat is now called "chubasquero". "Impermeable" is still accepted.
- Options: the version and build number are always visible, in a small bar at the bottom.
- My items: the buttons that said only "Delete" now say "Delete topic" ("Eliminar tema") and "Delete item"
  ("Eliminar elemento").

## [0.10.0] - 2027-01-02

### Added

- Statistics: a second chart shows the percentage of questions with mistakes, so that days with many and
  with few questions can be compared. In the list by item, a bar shows the wrong tries of each item.

### Changed

- Choosing from four names or pictures: items that look alike are no longer offered in the same question.
  For now these are chestnut and hazelnut, and orange, mandarin and peach. They can still meet when too
  few items of the topic are shown to fill the four places.

## [0.9.1] - 2027-01-01

### Changed

- Choosing from four pictures: the button on the card after a wrong tap says "OK" ("Aceptar" in Spanish)
  instead of "Continue", which sounded like going to the next item.

## [0.9.0] - 2027-01-01

### Added

- New topic, Nuts: walnut, almond, hazelnut, pistachio, chestnut and sunflower seeds, each with a drawing
  and a photo. They also appear in the mixed run.
- Choosing from four pictures: the card after a wrong tap has a "Continue" button, to try again without
  waiting. Without it, the card still closes by itself after five seconds.
- My items: the pictures of an item can be put in another order, with large up and down buttons. The first
  one is used when choosing from four pictures.

### Changed

- Peanuts moved from Legumes to Nuts. Their statistics are kept, and they stay hidden if they were hidden
  one by one. If the whole Legumes topic was hidden, peanuts now appear under Nuts.

### Fixed

- My items: deleting a picture was hard. Its button was small, hidden on dark pictures, and off the screen for
  the fourth picture on a phone. It is now large, beside the picture, and asks first.
- My items: a new picture always goes last. Before, it took the place of a deleted one.

## [0.8.1] - 2026-12-31

### Changed

- "Automatic next" moves on after three seconds instead of four.
- Choosing from four pictures: the card after a wrong tap stays for five seconds instead of four.

## [0.8.0] - 2026-12-31

### Added

- Statistics, opened from Options: for a week, month, quarter or year, how many questions were answered,
  how many were right first time, and how many wrong tries each item took before the right answer. The
  results are saved only on the device, starting with this version, and can only be viewed.

### Changed

- Documentation only: the README shows the statistics screen.

### Fixed

- Choosing from four pictures: a wrong tap is now impossible to miss. A large card in the center repeats
  the name we are looking for, and shows and names the tapped picture. Both are read aloud when "Speak
  the names aloud" is on. The card stays for four seconds and appears after every wrong tap, also when
  the same picture is tapped again; before, a second tap on it did nothing.

## [0.7.0] - 2026-12-31

### Added

- New topic, Colors: red, blue, yellow, green, orange, pink, purple, brown, black, white and grey, each
  shown as a plain patch of color. They also appear in the mixed run.

### Changed

- Choosing from four pictures: after a wrong tap, the name of the tapped picture is shown for three
  seconds, and read aloud when "Speak the names aloud" is on. A new switch in Options turns this off.
- Guide: it now runs each time the app is opened, or after 30 minutes away, for players who do not
  remember it. After the first time, the main screen only explains how to start. It never interrupts a
  game in progress. "Show the guide each time the app opens" in Options turns it off.
- Spanish: the fridge is now called "frigorífico". "Nevera" is still accepted.
- Documentation only: the main screen screenshot shows the new topic.

### Fixed

- The blender has a new first picture; the earlier one is now its last picture.
- Options: long labels no longer touch their switch.
- The first flat cap picture fills its frame, so it no longer looks small among four pictures.

## [0.6.0] - 2026-12-31

### Added

- Guide: the first time the main screen and a game open, a short guide darkens the screen, highlights
  one part at a time and explains it. It can be read aloud or skipped, and never moves on by itself.
  "Show the guide again" in Options runs it again.

### Changed

- Documentation only: the README has a Download section that points to the Releases page,
  and the screenshots show version 0.5.0.

## [0.5.0] - 2026-12-29

### Added

- Advanced mode, "Edit my items": add your own topics and items, with an emoji for each topic, and up to
  four pictures per item, taken with the camera or chosen from the gallery. Each item can also have
  other names or plurals, which count as correct answers. Your own topics and items can be edited and
  deleted, and deleting removes their pictures.
- Advanced mode, "Choose items": hide a single item, or a whole section with its switch. Built-in topics
  and items can only be hidden, not deleted.
- Speech: a 🔊 button reads names aloud in the app language, in the choose-from-four modes. Each option
  has its own speaker, and "Speak the names aloud" in Options turns them off. Tapping it after a success
  or reveal adds one second to automatic next.
- How to answer has three choices: type the name, choose from four names, or choose from four pictures
  (the name is shown and the player taps the picture).
- Options: automatic next (moves on four seconds after each success or reveal), an always-visible hint
  button, and keep the screen on during a game (on by default).
- Blueberries (arándanos) and raspberries (frambuesas).

### Changed

- Credits sits in the top row of Options, beside "Back to start", at the same height. Back buttons on
  every screen are at the same height.
- Own topics show a notice while they have fewer than four items, because a game needs four choices.
- Tapping the picture shows the next picture (and starts again after the last one).
- Hints appear in a clear box in the middle of the screen.
- Success and the Next button are an overlay in the middle of the screen.
- Automatic next moves on four seconds after each success or reveal.
- Saving an own item shows a message and returns to its topic.

### Removed

- The vibration option.

## [0.4.0] - 2026-12-29

### Added

- Sound (when switched on): a "ta-da" after each correct answer, and a fanfare when a round is
  completed. The sounds are generated by `tools/make_sounds.py`, so there are no recordings.
- Spanish: "anorak", "pelliza" and "gabardina" are accepted for coat (abrigo).

### Changed

- The last item of a round shows "Finish" (Terminar) instead of "Next".
- The Credits screen has a "Back" button at the bottom as well as the top, and its links are
  tappable. Licence links and change notes are added for ARASAAC, Twemoji and the Flickr photos.
- Replaces the single beep with the sounds above.

## [0.3.0] - 2026-12-29

### Added

- Credits screen (Options): who made each picture and under which licence, with links.
- Items: calzoncillo (underpants), camiseta interior (undershirt) and bragas (knickers),
  with ARASAAC pictograms and photos.
- Oil: an "oil" (aceite) item that uses the olive oil pictures. Olive oil and sunflower oil
  stay as they are.
- Orange: an ARASAAC pictogram as the first picture, with the CC0 illustration second.

### Changed

- Shoes: the first (female) pictogram is removed.
- Plum: the cluster-of-fruit picture is removed.
- Spanish: "chubasquero" is accepted for raincoat (impermeable).
- Belt, male pajamas, jacket, hat, socks, sweater, tie, shoes, raincoat, coat and shirt have
  one or two photos each, as chosen by the project owner.

### Removed

- The seatbelt pictogram from belt, a female pajamas photo, and the first female dress
  pictogram.

## [0.2.0] - 2026-12-28

### Added

- Advanced mode (Options). Switch it on to get "Choose items", a list of every item by
  topic with a switch for each. Switched-off items never appear in a game, including as
  wrong answers in "pick from four"; a topic with no items left is hidden.
- Pictures for the items: pictograms from [ARASAAC](https://arasaac.org/) (CC BY-NC-SA 4.0),
  real photos (CC BY, CC BY-SA, CC0, Pixabay and Pexels licences), a few icons (Flaticon,
  CC0, Twemoji CC BY 4.0), and some photos by the project owner. Each file's licence and
  credit are listed in `IMAGE-LICENSES.md`.
- Items: mandarin, cooker hood, stove, gorra (flat cap), and an AI-generated gloves
  picture, marked as such in the credits.

### Changed

- Items per topic vary now (the catalog no longer aims for 15 per topic).
- Spanish names: "brécol" for broccoli, "gorro" for cap, "gorra" for flat cap, "ganso"
  for goose ("oca" accepted), "gallina" for chicken, "moto" for motorcycle, "jersey" for
  sweater ("suéter" accepted). "brocoli", "bici" and "suéter" are accepted as answers too.
- The topic name appears above the picture in the game.
- Options shows the app name, version and build at the bottom.

### Removed

- Items with no good picture or an unclear name: jumpsuit, cardigan, scooter, ship,
  kidney, black, lima, mung and green beans, pinto beans, soybeans, soy milk, food
  processor, shawl, lupins, split peas, jeans and broad beans.

## [0.1.0] - 2026-12-27

First playable version.

### Added

- Main screen with nine category cards and a "Mix" card that draws from all of them.
- Game: a run of 5, 10, 15 or 20 items (default 10), each with up to four photos
  you can swipe or step through with buttons. A counter shows "Item 3 of 10".
- Two ways to answer: type the name, or pick it from four names.
- Hints: first letter after 3 wrong attempts, first and last letter after 4, and the
  answer is shown after 5. Answers ignore case, accents, spaces, articles and
  plurals; a few synonyms are accepted.
- Success feedback: a check mark, a "Correct!" banner and small confetti, with a
  "Next" button so the player sets the pace. Optional sound and vibration.
- End-of-run summary with "Play again" and "Back to main".
- Options: language (Spanish, English, French, German, Finnish, Italian,
  Portuguese, Romanian), items per game, answer mode, dark mode, sound and
  vibration. Settings are kept between sessions.
- Leave-game confirmation, also used by the back button.
- Unit tests for answer checking, hints, run building, game state and the catalogue.

### Notes

- Item photos are not bundled yet. Until they are added to `app/src/main/assets/images/`,
  the game shows a "Picture coming soon" placeholder.
- The app asks for no permissions and needs no network access.
