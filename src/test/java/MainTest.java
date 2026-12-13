import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MainTest {
    private static final InputStream ORIGINAL_IN = System.in;
    private static final PrintStream ORIGINAL_OUT = System.out;
    private static final PrintStream ORIGINAL_ERR = System.err;

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;

    @BeforeEach
    void captureOutput() {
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

    private String run(String script) {
        System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
        Main.main(new String[0]);
        // Strip color codes while preserving the screen-clearing sequences.
        return out.toString(StandardCharsets.UTF_8)
            .replaceAll("\\u001B\\[[0-9;]*m", "")
            .replace("\r\n", "\n");
    }

    @Test
    void visitsEveryScreenThenQuits() {
        String output = run("1\n\n2\nq\n\n3\nq\n\nbogus\n\nq\n");

        assertTrue(output.contains("pakettimies"));
        assertTrue(output.contains("| STATUS"));
        assertTrue(output.contains("System: ONLINE"));
        assertTrue(output.contains("| TOOLS"));
        assertTrue(output.contains("[1] Update"));
        assertTrue(output.contains("| SETTINGS"));
        assertTrue(output.contains("Unknown command: bogus"));
        assertTrue(output.endsWith("Goodbye.\n"));
        assertEquals(5, count(output, "[1] Status"), "main menu is rendered once per command");
        assertEquals(4, count(output, "Press Enter to return..."), "each screen and the error wait for Enter");
        assertEquals("", err.toString(StandardCharsets.UTF_8));
    }

    @Test
    void addAndRemoveUseFileNameAndDirectory(@TempDir Path tempDir) {
        Path file = tempDir.resolve("main-test.txt");
        String output = run("2\n3\nmain-test.txt\n" + tempDir + "\n\n"
                + "2\n4\nmain-test.txt\n" + tempDir + "\n\nq\n");

        assertTrue(output.contains("Created at: " + file));
        assertTrue(output.contains("File deleted."));
        assertFalse(Files.exists(file));
        assertFalse(output.contains("Demo"));
        assertEquals("", err.toString(StandardCharsets.UTF_8));
    }

    @Test
    void acceptsWordCommandsInAnyCase() {
        String output = run("STATUS\n\nTools\nq\n\nsettings\nq\n\nQUIT\n");

        assertTrue(output.contains("| STATUS"));
        assertTrue(output.contains("| TOOLS"));
        assertTrue(output.contains("| SETTINGS"));
        assertFalse(output.contains("Unknown command"));
        assertTrue(output.endsWith("Goodbye.\n"));
    }

    @Test
    void exitQuitsToo() {
        String output = run("exit\n");

        assertEquals(1, count(output, "[1] Status"));
        assertFalse(output.contains("Unknown command"));
        assertTrue(output.endsWith("Goodbye.\n"));
    }

    @Test
    void trimsWhitespaceAroundCommands() {
        String output = run("   1   \n\n\t q \n");

        assertTrue(output.contains("| STATUS"));
        assertFalse(output.contains("Unknown command"));
        assertTrue(output.endsWith("Goodbye.\n"));
    }

    @Test
    void emptyLineIsAnUnknownCommand() {
        String output = run("\n\nq\n");

        assertTrue(output.contains("Unknown command: \n"));
        assertTrue(output.endsWith("Goodbye.\n"));
    }

    @Test
    void clearsTheScreenBeforeEveryMenu() {
        String output = run("q\n");

        assertTrue(output.startsWith("\033[H\033[2J"));
        assertEquals(2, count(output, "\033[H\033[2J"), "once for the menu, once before Goodbye");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1\n", "2\n", "2\n1\n", "3\n", "bogus\n", "1\n\n", "2"})
    void exitsCleanlyWhenInputEnds(String script) {
        String output = run(script);

        assertTrue(output.endsWith("Goodbye.\n"));
        assertEquals(1, count(output, "Goodbye."));
        assertEquals("", err.toString(StandardCharsets.UTF_8));
    }

    private static int count(String text, String needle) {
        int count = 0;
        for (int index = text.indexOf(needle); index >= 0; index = text.indexOf(needle, index + needle.length())) {
            count++;
        }
        return count;
    }

}
