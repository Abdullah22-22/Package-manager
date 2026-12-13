# Localization Framework Documentation

## 1. Introduction

The Pakettimies application uses localization to support users who speak different languages. Localization allows the application to display text in the language selected by the user.

The project uses Java's built-in `ResourceBundle` and `Locale` classes to manage translations. This approach separates the application's text from its Java code, making translations easier to maintain and update.

## 2. Localization Framework

The application uses the following Java classes:

- **ResourceBundle:** Loads translated text from language-specific properties files.
- **Locale:** Represents the language selected by the user.
- **MissingResourceException:** Handles missing translation keys.

These classes are included in the Java standard library, so no additional localization dependency is required.

## 3. Project Structure

The localization implementation is organized into two main locations.

**Java class:**

`src/main/java/i18n/Messages.java`

**Translation files:**

```text
src/main/resources/i18n/
    messages.properties
    messages_fi.properties
    messages_ar.properties
    messages_ja.properties
```

The properties files contain translations for different languages.

| File | Language |
|---|---|
| messages.properties | Default language (English) |
| messages_fi.properties | Finnish |
| messages_ar.properties | Arabic |
| messages_ja.properties | Japanese |

Arabic and Japanese use non-Latin writing systems, supporting the multilingual requirements of Sprint 5.

## 4. How Localization Works

The `Messages.java` class manages the application's translations.

It defines the resource bundle name:

```java
private static final String BUNDLE = "i18n.messages";
```

The application initially loads the English resource bundle:

```java
private static ResourceBundle bundle =
    ResourceBundle.getBundle(BUNDLE, Locale.ENGLISH);
```

The `setLocale()` method changes the selected language:

```java
public static void setLocale(Locale locale) {
    bundle = ResourceBundle.getBundle(BUNDLE, locale);
}
```

The `get()` method retrieves translated text using a translation key:

```java
public static String get(String key) {
    try {
        return bundle.getString(key);
    } catch (MissingResourceException e) {
        return "!" + key + "!";
    }
}
```

If a translation key cannot be found, the application returns the key surrounded by exclamation marks.

For example:

`!settings.language!`

This makes missing translation keys easier to identify during testing.

## 5. Translation Files

Translations are stored in `.properties` files using a key-value format.

For example, the default translation file contains:

```properties
menu.settings=Settings
menu.quit=Quit
settings.language=Language
settings.english=English
settings.finnish=Suomi
settings.arabic=العربية
settings.japanese=日本語
```

Each language file uses corresponding translation keys with text translated into the target language.

Using consistent keys allows the application to retrieve the appropriate translation without changing the Java code.

## 6. Adding a New Language

A new language can be added by following these steps:

1. Create a new `.properties` file inside `src/main/resources/i18n/`.
2. Name the file using the appropriate language code, such as `messages_de.properties` for German.
3. Copy the translation keys from the default properties file.
4. Translate the values into the new language.
5. Add the new language to the application's language selection interface.
6. Use `Messages.setLocale()` to load the appropriate locale.
7. Test the translations and application layout.

The translation keys should remain the same across all language files.

## 7. Localization Testing

Localization should be tested to confirm that translations are displayed correctly.

The following checks are important:

- Confirm that each available language can be selected.
- Check that translated text appears correctly.
- Verify that non-Latin characters, including Arabic and Japanese, are displayed correctly.
- Check whether longer translations fit inside buttons, labels, and other GUI elements.
- Confirm that changing languages updates the relevant interface text.
- Check that missing translation keys are handled correctly.
- Verify right-to-left layout behavior where Arabic support requires it.

These checks should be performed in the running application. The existence of translation files alone does not confirm that every GUI element has been localized.

## 8. Package Content

Package names and descriptions can be translated separately from interface labels.
Open **Tools → Browse packages → Translate package**, enter the package ID and
translated content, and save. The translation uses the language selected in Settings.
Only the repository owner can save translations; guests can browse packages.

Translations are stored in the existing `package_translation` table, with one row per
package and language. Saving again replaces that language's translation. Regional
locales such as `fi-FI` use the language code `fi`.

Package browsing uses the selected language and falls back to the original name and
description when a translation is missing. Original package records stay unchanged.
`PackageService.findAll(Locale)` and `findById(long, Locale)` provide localized reads;
the overloads without a locale still return original content.

## 9. Conclusion

Pakettimies uses Java's built-in localization functionality through `ResourceBundle`, `Locale`, and the `Messages.java` class.

Translation files are stored separately from the application logic, allowing languages to be maintained and extended without rewriting the main functionality.

The current project structure includes translation resources for English, Finnish, Arabic, and Japanese. Additional testing is needed to confirm that all translated interface elements display and behave correctly across the supported languages.
