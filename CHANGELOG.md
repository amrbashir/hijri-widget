# Changelog

## [Unreleased]

### Changed

- Each widget can now choose its own city or use your device location for Maghrib and Fajr.
- Reporting an issue from Settings → Logs now requires a description. The email draft includes your description and attaches the app logs.
- General enhancements and improvements

### Fixed

- Fixed the bottom navigation covering the end of a screen when the device uses three-button navigation.
- Fixed the keyboard covering the padding fields in Layout.
- Made the delete and close buttons in the date editor easier to tap.
- Fixed cut-off text in the date editor when you add a component in Arabic or with large text.

## [2.1.0] - 2026-12-01

### Added

- Added lock screen widget support, including Samsung Galaxy phones.
- Added Maghrib (sunset) and Fajr (dawn) options to Day Start, so the Hijri day starts at your location's sunset or dawn, which changes through the year.

### Fixed

- Fixed back button clipping and navigation bar jumps.
- Fixed bottom navigation sitting too close to the screen edge when the system gesture bar is hidden.
- Improved screen reader labels and selection states for buttons, preference choices, color swatches, and navigation.

### Changed

- Horizontal padding now uses fixed Left and Right sides in all device languages, in both widgets and previews. Existing padding values are preserved.

## [2.0.1] - 2026-11-14

### Added

- Added a button to copy app logs from the Logs screen.

### Fixed

- Fixed widgets staying on "Loading..." forever after updating to 2.0.0, including newly added widgets.

## [2.0.0] - 2026-11-11

### Added

- Added an internal Logs screen with an option to email app logs. Nothing is sent automatically.

- Added primary, secondary, and tertiary Material You color choices for widget text and backgrounds.
- Added system font selection and font weight options for each widget.
- Added per-widget text alignment and padding controls.
- Added a visual date editor with draggable components, editable rows, and component options.
- Each widget can now be customized separately, existing settings are carried over to all placed widgets.
- Widget settings can now also be opened from the home screen on Pixel and other stock launchers, by long-pressing the widget and choosing "Settings".
- Added an "Add widget" button in the app to place a new widget on the home screen.
- Widget previews in the app now show the home screen wallpaper.

### Fixed

- Fixed a grey screen showing briefly while the app is opening.
- Fixed "Day Offset" also changing the day of the week, it now only shifts the Hijri date.
- Fixed the widget showing the previous Hijri date all day when "Day Start" is set to an AM time.
- Fixed the widget stopping to update daily if an update fails.
- Fixed a brief freeze when leaving the app.

### Changed

- New widgets now display dates in the device language by default, while existing widgets keep their chosen language.
- Widget settings opened from the home screen now show in a sheet floating over it.
- Minor updates and improvements

## [1.1.2] - 2025-10-19

### Fixed

- Fixed widget not working on Realme and Infinix devices

### Changed

- Minor updates and improvements

## [1.1.1] - 2025-10-16

### Fixed

- Fixed bullet points rendering for Arabic locale
- Fixed daily periodic scheduler on Android 11 and below which prevented the widget from updating the date automatically.

## [1.1.0] - 2025-10-15

### Added

- Added "Arabic" translation for the application.

### Fixed

- Choosing a PM time for "Day Start" will now properly change Hijri day **before** Gregorian day.
- Fixed stutter and lag when navigating between screens in the app.

## [1.0.2] - 2025-09-22

### Changed

- Improve About page look and feel

### Fixed

- Fix "Shadow" option resetting upon save
- Fix changing the input color field does not update the color picker

## [1.0.1] - 2025-08-29

### Fixed

- Fixed default min width and height of the widget too big

## [1.0.0] - 2025-08-28

### Added

- Added "Calendar Calculation Method" to choose between "Islamic", "Islamic Umm al-Qura" or "Islamic Civil" methods
- Added "Day Offset" option to adjust Hijri date by ±2 day to match local moon sightings or personal observance
- Added "Background Color" option to adjust the widget background color
- Added "Date Format" option to choose between pre-defined presets or fine-tune using manual format pattern.
- New Look and Feel for the settings app.

### Changed

- Allow using a transparent text color when using the "Custom Color" option
- Improved date update reliability to ensure the widget always shows the current date

### Removed

- Removed "Language" option, use the new "Date Format" option instead

## [0.11.2] - 2025-03-06

### Changed
- Minor updates and improvements

## [0.11.1] - 2025-02-28

### Added
- Update widget on click functionality

## [0.11.0] - 2024-12-11

### Added
- Option to change when the new day starts

### Fixed
- Fixed Arabic names for Jumada months

## [0.10.0] - 2024-10-25

### Changed
- Improved workers functionality
- Added CI workflow to publish to Google Play Store

## [0.9.0] - 2024-09-30

### Added
- Auto close configuration page when hitting save if opened from widget itself

### Changed
- Changed default cell width to 3 on Android 12 and higher

## [0.8.0] - 2024-06-08

### Added
- Restore to defaults button
- More accurate widget preview instead of an image in widgets picker on recent Android versions
- Open widget settings from launcher (visible when editing widget in launcher)
- New selected and unselected icons in settings
- Color picker shown below instead of a dialog

### Changed
- Automatically change the background color of the preview widget in settings when selected widget text color doesn't contrast well with the background
- Will no longer close the settings app when applying changes
- Will no longer navigate back in settings when choosing widget language or color

### Fixed
- Fixed text overlapping in widget preview when using a large text size

## [0.7.0] - 2024-06-07

### Added
- Enable or disable widget shadow
- Change widget text size
- Custom widget color

### Changed
- Switched the hijri date source to use Android built-in algorithm
- Reduced widget shadow blur to 1px

## [0.6.0] - 2024-05-17

### Changed
- New look for settings app

## [0.5.0] - 2024-05-13

### Added
- Change launcher icon each day with an icon that showcases the current day of the hijri month

## [0.4.0] - 2024-05-12

### Added
- Support for Dynamic (Material You), system, Dark and Light themes for the widget
- Dynamic themed icon

### Changed
- New updated icon

## [0.3.0] - 2024-05-07

### Added
- Preview image

### Changed
- Updated icon

### Fixed
- Fixed empty text in widget after first install, which required manual sync of database

## [0.2.0] - 2024-05-06

### Added
- Support dark theme in settings
- Support Material You in settings
- New app icon

## [0.1.0] - 2024-05-05

### Added
- Initial Release
