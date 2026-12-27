# Changelog

All notable changes to yopa are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[semantic versioning](https://semver.org/).

## [Unreleased]

### Changed

- 15 items per topic (135 in total), up from 10. Runs of 20 still repeat items.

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
