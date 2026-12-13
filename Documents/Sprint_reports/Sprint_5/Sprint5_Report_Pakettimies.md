# Sprint 5 Report – Pakettimies

## Sprint Goal
The goal of Sprint 5 was to add localization to the Pakettimies application, supporting Finnish, Arabic, and Japanese alongside English, and allow users to select their language in the CLI and JavaFX GUI.

## Completed User Stories / Tasks
* Added a shared localization framework using Java's `ResourceBundle` and `Locale` classes.
* Created separate translation files for English, Finnish, Arabic, and Japanese.
* Replaced hardcoded interface text with translation keys in the CLI and JavaFX GUI.
* Added language switching through the CLI Settings menu and a language selection dialog when starting the JavaFX GUI.
* Added support for displaying Arabic and Japanese text through the translation resources.
* Added unit tests for English, Finnish, and Arabic translations and missing translation keys.
* Updated existing application tests to work with the localized interface.
* Updated the Jenkins pipeline and JavaFX launch configuration to improve cross-platform support.
* Added Windows and Fedora Linux Docker launch instructions to the README.
* Created the Localization Framework Documentation, covering translation files, language switching, adding new languages, and testing.
* Updated the README with the Sprint 5 goal and a localization and language support section.

## Demo Summary
The Sprint 5 functionality provides a walkthrough of language selection in the CLI and JavaFX GUI and shows how interface text is loaded from the translation files. The CLI offers English, Finnish, Arabic, and Japanese through the Settings menu. The localization tests cover loading translations and handling missing keys. The updated documentation explains the localization structure and how to extend it with additional languages. Japanese selection in the GUI still requires a correction before all four languages can be demonstrated successfully there.

## What Went Well
Using a shared localization class kept translation handling in one place and allowed the CLI and GUI to use the same language resources. Separating translations from the application logic made it easier to add languages without changing the core package management functionality. Unit tests were added for the localization framework, and the documentation gives clear instructions for maintaining and extending the translations.

## What Could Be Improved
More manual testing is needed to confirm that translated text fits correctly in the GUI and that Arabic and Japanese characters display properly across different systems. Arabic right-to-left layout behavior should also be verified.  Automated localization tests should be expanded to cover Japanese and translation key consistency across all supported languages.

---

### Time Spent by Each Member

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|------------------|---|
| [Severi Kerkkä] | [JavaFX language selector, cross-platform support] | [15]             | Submitted |
| [Ville Valtasalo] | [Japanese localization, CLI language selection] | [Time]           | Submitted / Not Submitted |
| [Abdullah22-22] | [Localization framework, localization tests] | [13]             | Submitted |
| [farhamim222] | [Localization documentation, README update] | [Time]           | Submitted / Not Submitted |
| [Name] | [Task] | [Time]           | Submitted / Not Submitted |
