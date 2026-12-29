# Changelog

All notable changes to yopa are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[semantic versioning](https://semver.org/).

## [Unreleased]

### Changed

- Sound (when switched on): a "ta-da" after a correct answer, and a fanfare when a round is completed. Replaces the single beep.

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
