package i18n;

import org.junit.jupiter.api.Test;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.assertEquals;

class At30MessagesHarnessTest {

    @Test
    void missingKeyAndUnsupportedLocale() {
        Locale.setDefault(Locale.ENGLISH);

        Messages.setLocale(Locale.ENGLISH);
        String missing = Messages.get("uat.no.such.key");
        System.out.println("AT-30 missing key -> " + missing);
        assertEquals("!uat.no.such.key!", missing);

        Messages.setLocale(Locale.forLanguageTag("de"));
        System.out.println("AT-30 locale after de -> " + Messages.getLocale());
        System.out.println("AT-30 menu.status -> " + Messages.get("menu.status"));
        assertEquals(Locale.ENGLISH, Messages.getLocale());
        assertEquals("Status", Messages.get("menu.status"));
    }
}
