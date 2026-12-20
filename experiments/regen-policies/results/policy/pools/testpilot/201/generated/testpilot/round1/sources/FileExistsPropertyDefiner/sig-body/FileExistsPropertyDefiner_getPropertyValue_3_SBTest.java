package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 * The single test method covers the three relevant branches:
 * <ul>
 *   <li>path not set → returns {@code null}</li>
 *   <li>path points to an existing file → returns {@code "true"}</li>
 *   <li>path points to a non‑existing file → returns {@code "false"}</li>
 * </ul>
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // 1. No path set → should return null
        definer.setPath(null);
        assertNull("When path is null the property value must be null", definer.getPropertyValue());

        // 2. Path points to an existing file → should return "true"
        Path tempFile = Files.createTempFile("logback-test", ".tmp");
        try {
            File file = tempFile.toFile();
            definer.setPath(file.getAbsolutePath());
            assertEquals("true", definer.getPropertyValue());
        } finally {
            // Ensure the temporary file is deleted for the next step
            Files.deleteIfExists(tempFile);
        }

        // 3. Path points to a non‑existing file → should return "false"
        // (reuse the same absolute path, which now no longer exists)
        definer.setPath(tempFile.toAbsolutePath().toString());
        assertEquals("false", definer.getPropertyValue());

        // Additional sanity check: an empty string is treated like a missing path
        definer.setPath("");
        assertNull("Empty path should be treated as missing and return null", definer.getPropertyValue());

        // And a string containing only spaces should also be treated as missing
        definer.setPath("   ");
        assertNull("Whitespace‑only path should be treated as missing and return null", definer.getPropertyValue());

        // Verify that the helper correctly identifies the missing‑path condition
        // (this is not strictly required for the test but demonstrates the internal logic)
        assertTrue("OptionHelper should consider empty string null or empty",
                OptionHelper.isNullOrEmptyOrAllSpaces(definer.getPath()));
    }
}
