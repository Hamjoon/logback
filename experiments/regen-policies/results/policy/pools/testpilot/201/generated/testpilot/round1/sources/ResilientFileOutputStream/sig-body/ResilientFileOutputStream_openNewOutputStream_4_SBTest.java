package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@code openNewOutputStream()} method of {@link ResilientFileOutputStream}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns a {@link BufferedOutputStream}.</li>
 *   <li>The internal {@code fos} field is set to a {@link FileOutputStream} that appends to the target file.</li>
 *   <li>Data written through the returned stream is correctly appended to the file.</li>
 * </ul>
 */
public class ResilientFileOutputStream_openNewOutputStream_4_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // 1. Create a temporary file with some initial content.
        Path tempPath = Files.createTempFile("rfos-test", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();
        String initial = "initial line\n";
        Files.write(tempPath, initial.getBytes());

        // 2. Instantiate ResilientFileOutputStream and inject the temporary file via reflection.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream();
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(rfos, tempFile);

        // 3. Invoke the method under test.
        OutputStream os = rfos.openNewOutputStream();

        // 4. Verify that the returned stream is a BufferedOutputStream.
        assertTrue("Returned stream should be a BufferedOutputStream",
                os instanceof BufferedOutputStream);

        // 5. Verify that the internal 'fos' field is now a non‑null FileOutputStream.
        Field fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
        fosField.setAccessible(true);
        Object fosObj = fosField.get(rfos);
        assertNotNull("Internal fos field must be set", fosObj);
        assertTrue("Internal fos field should be a FileOutputStream",
                fosObj instanceof FileOutputStream);

        // 6. Write additional data through the returned stream and flush/close it.
        String appended = "appended line\n";
        os.write(appended.getBytes());
        os.flush();
        os.close();

        // 7. Read back the file content and verify that the new data was appended.
        String fileContent = new String(Files.readAllBytes(tempPath));
        assertTrue("File should contain the initial content",
                fileContent.startsWith(initial));
        assertTrue("File should contain the appended content at the end",
                fileContent.endsWith(appended));
    }
}
