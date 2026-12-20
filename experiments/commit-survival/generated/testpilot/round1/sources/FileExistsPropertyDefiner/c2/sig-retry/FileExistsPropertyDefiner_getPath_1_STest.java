package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link FileExistsPropertyDefiner#getPath()}.
 *
 * The original test used a non‑existent {@code setFile(String)} method.
 * In the current Logback version the file path is stored in a private
 * field named {@code file}.  The test now sets this field via reflection,
 * which works regardless of the visibility or existence of a public
 * setter.
 */
public class FileExistsPropertyDefiner_getPath_1_STest {

    /**
     * Sets the internal {@code file} field of {@link FileExistsPropertyDefiner}
     * using reflection.
     *
     * @param definer the instance to configure
     * @param path    the file path to assign
     */
    private static void setFilePath(FileExistsPropertyDefiner definer, String path) {
        try {
            Field fileField = FileExistsPropertyDefiner.class.getDeclaredField("file");
            fileField.setAccessible(true);
            fileField.set(definer, path);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set file path via reflection", e);
        }
    }

    @Test
    public void testGetPath() throws IOException {
        // ----- scenario 1: file exists -----
        File existingFile = File.createTempFile("logback-test", ".tmp");
        // ensure the file really exists on disk
        assertTrue("Temp file should exist", existingFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        setFilePath(definer, existingFile.getAbsolutePath());

        String path = definer.getPath();
        // getPath should return the absolute path of the existing file
        assertEquals("Returned path must match the file's absolute path",
                     existingFile.getAbsolutePath(), path);

        // ----- scenario 2: file does NOT exist -----
        File nonExistingFile = new File(existingFile.getParentFile(),
                                        "nonexistent-" + System.nanoTime() + ".tmp");
        // sanity check that the file really does not exist
        assertFalse("File must not exist for this part of the test", nonExistingFile.exists());

        setFilePath(definer, nonExistingFile.getPath());
        String missingPath = definer.getPath();
        // getPath should return null when the file cannot be found
        assertNull("Returned path must be null for a non‑existent file", missingPath);
    }
}
