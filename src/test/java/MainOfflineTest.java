import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MainOfflineTest {
    private static final InputStream ORIGINAL_IN = System.in;
    private static final PrintStream ORIGINAL_OUT = System.out;
    private static final PrintStream ORIGINAL_ERR = System.err;

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;

    @BeforeEach
    void captureOutput() {
        String url = System.getenv("DB_URL");
        assumeTrue(url != null && url.startsWith("jdbc:pakettimies-offline:"),
                "only meaningful when the database is unreachable (run through `mvn test`)");

        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setIn(ORIGINAL_IN);
        System.setOut(ORIGINAL_OUT);
        System.setErr(ORIGINAL_ERR);
    }

    @Test
    void reportsQueryConnectionFailureAndReturnsToTheMenu() {
        System.setIn(new ByteArrayInputStream("2\n2\n\nq\n".getBytes(StandardCharsets.UTF_8)));
        Main.main(new String[0]);

        String error = err.toString(StandardCharsets.UTF_8);
        assertTrue(error.contains("Unable to load users: "), error);
        assertTrue(out.toString(StandardCharsets.UTF_8).contains("Goodbye."));
    }
}
