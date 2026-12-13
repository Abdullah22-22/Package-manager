package i18n;

import java.util.Locale;

public class Messages {

    private static final MessageContext CONTEXT = new MessageContext();

    private Messages() {
    }

    public static MessageContext context() {
        return CONTEXT;
    }

    public static void setLocale(Locale locale) {
        CONTEXT.setLocale(locale);
    }

    public static Locale getLocale() {
        return CONTEXT.getLocale();
    }

    public static String get(String key) {
        return CONTEXT.get(key);
    }
}
