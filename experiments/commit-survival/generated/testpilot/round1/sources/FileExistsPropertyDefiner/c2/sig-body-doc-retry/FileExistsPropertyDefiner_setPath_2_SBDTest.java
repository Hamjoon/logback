package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 *
 * The original test attempted to invoke {@code start()} on {@link FileExistsPropertyDefiner},
 * but that class does not expose a {@code start()} method (it does not implement the
 * {@code LifeCycle} interface in this version of Logback).  The property value is
 * computed directly in {@code getPropertyValue()}, so the test can simply call that
 * method after setting the path.
 */
public class FileExistsPropertyDefiner_setPath_2_SBDTest {

    @Test
    public void testSetPath() throws IOException {
        // ----- Scenario 1: path points to an existing file -----
        Path existingFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            FileExistsPropertyDefiner definerExists = new FileExistsPropertyDefiner();
            definerExists.setPath(existingFile.toAbsolutePath().toString());

            // The property value should be the string "true"
            assertEquals("true", definerExists.getPropertyValue());
        } finally {
            Files.deleteIfExists(existingFile);
        }

        // ----- Scenario 2: path points to a non‑existing file -----
        String nonExistingPath = existingFile.toAbsolutePath().toString() + ".doesNotExist";
        FileExistsPropertyDefiner definerMissing = new FileExistsPropertyDefiner();
        definerMissing.setPath(nonExistingPath);

        // The property value should be the string "false"
        assertEquals("false", definerMissing.getPropertyValue());
    }
}
