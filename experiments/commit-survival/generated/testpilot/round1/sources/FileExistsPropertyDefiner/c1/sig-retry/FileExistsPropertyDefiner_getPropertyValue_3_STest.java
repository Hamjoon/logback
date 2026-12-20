package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    /**
     * Helper that injects the file path into a {@link FileExistsPropertyDefiner}
     * instance via reflection. This avoids a direct call to a non‑existent
     * {@code setFile(String)} method in the version of Logback used for the
     * kata.
     *
     * @param definer the instance to configure
     * @param filePath the absolute file path to set
     * @throws ReflectiveOperationException if the underlying field cannot be accessed
     */
    private static void setFileViaReflection(FileExistsPropertyDefiner definer, String filePath)
            throws ReflectiveOperationException {
        Field fileField = FileExistsPropertyDefiner.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(definer, filePath);
    }

    @Test
    public void testGetPropertyValue() throws IOException, ReflectiveOperationException {
        // 1. Verify that an existing file yields "true"
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
            setFileViaReflection(definer, tempFile.toAbsolutePath().toString());

            String resultWhenExists = definer.getPropertyValue();
            assertEquals("true", resultWhenExists);
        } finally {
            // Ensure the temporary file is removed for the next part of the test
            Files.deleteIfExists(tempFile);
        }

        // 2. Verify that a non‑existent file yields "false"
        FileExistsPropertyDefiner definerMissing = new FileExistsPropertyDefiner();
        setFileViaReflection(definerMissing, tempFile.toAbsolutePath().toString()); // same path, now deleted

        String resultWhenMissing = definerMissing.getPropertyValue();
        assertEquals("false", resultWhenMissing);
    }
}
