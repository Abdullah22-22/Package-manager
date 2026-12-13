package fileControl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileControlTest {
    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;

    @AfterEach
    void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    void createsFileWithEnteredNameAndDirectory(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("created.txt");
        System.setIn(new ByteArrayInputStream(("created.txt\n" + tempDir + "\n").getBytes(StandardCharsets.UTF_8)));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        CreateFile.main(new String[0]);

        assertTrue(Files.isRegularFile(file));
        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("File name to create: "));
        assertTrue(text.contains("Directory path: "));
    }

    @Test
    void deletesFileWithEnteredNameAndDirectory(@TempDir Path tempDir) throws Exception {
        Path file = Files.createFile(tempDir.resolve("delete.txt"));
        System.setIn(new ByteArrayInputStream(("delete.txt\n" + tempDir + "\n").getBytes(StandardCharsets.UTF_8)));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        DeleteFile.main(new String[0]);

        assertFalse(Files.exists(file));
        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("File name to delete: "));
        assertTrue(text.contains("Directory path: "));
        assertTrue(text.contains("First deletion: true"));
        assertTrue(text.contains("Second deletion: false"));
    }
}
