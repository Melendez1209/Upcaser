# Changelog

All notable changes to this project will be documented in this file. The format is based
on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.2.0] - 2026-11-28

### Added

- New setting to automatically disable Upcaser while the caret is inside a Markdown code block. The status bar reflects
  the automatic closure and the previous state is restored when the caret leaves the code block, but only when the
  plugin had been closed by this feature. The setting is greyed out when the Markdown plugin is not installed or
  enabled

### Fixed

- Markdown code block detection now covers blank lines, empty blocks and blocks that are being typed, and no longer
  re-enables the plugin from a half-updated document during a write action

## [2.1.0] - 2026-11-28

### Added

- New setting to ignore an automatic capitalisation that the user rejected with undo: typing the same word again keeps
  it lowercase once

### Fixed

- The deprecated `Document.addDocumentListener(DocumentListener)` overload is no longer used

## [2.0.0] - 2026-10-21

### Added

- The automatic capitalisation now also applies to the multi-line text boxes of the IDE, such as the commit message
  field, the AI chat input or the description fields of the VCS integrations
- New setting to enable or disable the capitalisation inside the IDE text boxes
- The capitalisation rules have been extracted into a reusable engine that is shared by the file editors and the text
  boxes
- New action that applies the Upcaser capitalisation rules to the selected text, bound to `Ctrl+Alt+U` and available in
  the editor context menu
- The shortcut of the new action can be changed or unbound in the settings of the plugin or in the keymap of the IDE
- Markdown list support: the first letter after list markers (`-`, `*`, `+`, `1.`, `10.`, etc.) is capitalised, with
  support for indented sub-lists
- New setting to enable or disable the capitalisation inside Markdown lists

### Fixed

- The automatic capitalisation no longer interferes with the undo of a text box, only freshly typed characters are
  capitalised
- Single line inputs, such as branch names or search fields, are no longer touched

### Known limitations

- Text boxes that are rendered inside a browser, such as the pull request forms of the GitHub and GitLab plugins, cannot
  be supported by a plugin

## [1.2.3] - 2026-10-03

### Added

- New setting to show or hide the status bar widget
- The plugin name "Upcaser" is now kept untranslated in every language

### Fixed

- Re-enabling the status bar widget after hiding it now works without restarting the IDE

## [1.2.2] - 2026-08-28

### Changed

- Status bar widget toggles immediately on first click and detects a double click within 500 ms to open settings instead

### Fixed

- Space insertion after an ellipsis no longer leaves the caret on the wrong side, so the following word is correctly
  capitalised
- Fixed the `testCapitalizeAtBeginningOfFile` and `testEllipsisCapitalizationAndSpacing` unit tests

## [1.2.1] - 2026-08-15

### Added

- Double-clicking the Upcaser status bar widget now opens the Upcaser settings

### Fixed

- Completed localisation data for all supported languages (US English, British English, Simplified Chinese, Traditional
  Chinese)

## [1.2.0] - 2026-03-14

### Added

- Automatic capitalisation for Markdown headers (1-6 '#' followed by space)
- Multi-language support for settings (Simplified Chinese, Traditional Chinese, English, British English)
- Added 'Auto Add Space' feature for punctuation marks
- Enhanced shortcut configuration with reset and clear options

## [1.1.0] - 2025-1-24

### Added

- Status bar widget showing current activation status
- Enhanced settings management and configuration options
- Support for ellipsis (...) punctuation marks
- Improved user interface with visual feedback
- Better integration with IntelliJ Platform

### Changed

- Plugin now works with any text file format, not limited to Markdown files
- Improved performance and reliability
- Enhanced toggle functionality with better user experience

### Fixed

- Various bug fixes and stability improvements
- Better handling of edge cases in text processing

## [1.0.3] - 2025-6-21

### Added

- Initial release of Upcaser plugin
- Automatic capitalisation after sentence-ending punctuation marks
- Support for periods, exclamation marks, question marks, and ellipsis
- Customisable keyboard shortcuts (Ctrl+Shift+X by default)
- Toggle functionality to enable/disable the feature
- Settings panel in IntelliJ IDEA preferences
- Notification system for user feedback

### Features

- Real-time text processing while typing
- Works with any text file format
- Configurable through IntelliJ IDEA settings
- Supports multiple languages and character sets

[Unreleased]: https://github.com/Melendez1209/Upcaser/compare/v2.2.0...HEAD
[2.2.0]: https://github.com/Melendez1209/Upcaser/compare/v2.1.0...v2.2.0
[2.1.0]: https://github.com/Melendez1209/Upcaser/compare/v2.0.0...v2.1.0
[2.0.0]: https://github.com/Melendez1209/Upcaser/compare/v1.2.3...v2.0.0
[1.2.3]: https://github.com/Melendez1209/Upcaser/compare/v1.2.2...v1.2.3
[1.2.2]: https://github.com/Melendez1209/Upcaser/compare/v1.2.1...v1.2.2
[1.2.1]: https://github.com/Melendez1209/Upcaser/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/Melendez1209/Upcaser/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/Melendez1209/Upcaser/compare/v1.0.3...v1.1.0
[1.0.3]: https://github.com/Melendez1209/Upcaser/commits/v1.0.3
