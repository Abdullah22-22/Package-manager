package i18n;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MessagesTest {

    @AfterEach
    void resetLocale() {
        Messages.setLocale(Locale.ENGLISH);
    }

    @Test
    void returnsEnglishByDefault() {
        assertEquals(Locale.ENGLISH, Messages.getLocale());
        assertEquals("Goodbye.", Messages.get("app.goodbye"));
        assertEquals("Status", Messages.get("menu.status"));
    }

    @Test
    void switchesToFinnish() {
        Messages.setLocale(new Locale("fi"));

        assertEquals("Heippa.", Messages.get("app.goodbye"));
        assertEquals("Työkalut", Messages.get("menu.tools"));
    }

    @Test
    void switchesToArabic() {
        Messages.setLocale(Locale.forLanguageTag("ar"));

        assertEquals("الحالة", Messages.get("menu.status"));
        assertEquals("خروج", Messages.get("menu.quit"));
    }



    @Test
    void missingKeyReturnsTheKeyInBangs() {
        assertEquals("!no.such.key!", Messages.get("no.such.key"));
    }
}
