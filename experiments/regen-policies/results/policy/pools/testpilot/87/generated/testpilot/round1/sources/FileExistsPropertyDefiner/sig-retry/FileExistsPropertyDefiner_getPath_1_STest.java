package ch.qos.logback.core.property;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPath_1_STest {

    /**
     * Sets the file path on a {@link FileExistsPropertyDefiner} instance.
     * <p>
     * The original Logback API historically exposed a {@code setFile(String)} method,
     * but some newer releases have removed it (the field is now private without a
     * public setter).  To keep the test compatible with all supported versions we
     * first try to invoke {@code setFile(String)} via reflection; if that fails we
     * fall back to setting the private {@code file} field directly.
     * </p>
     *
     * @param definer the instance to configure
     * @param path    the absolute path of the file to be used by the definer
     * @throws Exception if reflection fails
     */
    private static void setFile(FileExistsPropertyDefiner definer, String path) throws Exception {
        // Try the public (or package‑private) setter first
        try {
            Method setter = FileExistsPropertyDefiner.class.getMethod("setFile", String.class);
            setter.invoke(definer, path);
            return;
        } catch (NoSuchMethodException ignored) {
            // continue to field injection
        }

        // Fall back to direct field access
        Field fileField = FileExistsPropertyDefiner.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(definer, path);
    }

    @Test
    public void testGetPath() throws Exception {
        // ----- scenario 1: the file exists -----
        File existingFile = File.createTempFile("logback-test", ".tmp");
        // ensure the file stays on disk for the duration of the test
        existingFile.deleteOnExit();

        FileExistsPropertyDefiner definerWithExistingFile = new FileExistsPropertyDefiner();
        setFile(definerWithExistingFile, existingFile.getAbsolutePath());

        String obtainedPath = definerWithExistingFile.getPath();
        assertEquals(
                "The returned path should be the canonical path of the existing file",
                existingFile.getCanonicalPath(),
                obtainedPath
        );

        // ----- scenario 2: the file does NOT exist -----
        File nonExistingFile = new File(
                existingFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp"
        );
        // make absolutely sure it does not exist
        assertFalse("Test setup failure: the file should not exist", nonExistingFile.exists());

        FileExistsPropertyDefiner definerWithMissingFile = new FileExistsPropertyDefiner();
        setFile(definerWithMissingFile, nonExistingFile.getAbsolutePath());

        String missingPath = definerWithMissingFile.getPath();
        assertNull(
                "When the file does not exist, getPath() should return null",
                missingPath
        );
    }
}
