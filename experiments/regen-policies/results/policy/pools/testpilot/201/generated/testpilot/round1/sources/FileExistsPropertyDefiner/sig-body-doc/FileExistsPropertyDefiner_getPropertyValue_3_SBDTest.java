package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // Spy the definer so we can verify protected addError calls
        FileExistsPropertyDefiner definer = Mockito.spy(new FileExistsPropertyDefiner());

        // -------------------------------------------------
        // 1) Existing file → should return "true"
        // -------------------------------------------------
        Path existingFile = Files.createTempFile("logback-test", ".tmp");
        try {
            definer.setPath(existingFile.toString());
            assertEquals("true", definer.getPropertyValue());
        } finally {
            Files.deleteIfExists(existingFile);
        }

        // -------------------------------------------------
        // 2) Non‑existing file → should return "false"
        // -------------------------------------------------
        Path nonExisting = existingFile.resolveSibling("does-not-exist.tmp");
        definer.setPath(nonExisting.toString());
        assertEquals("false", definer.getPropertyValue());

        // -------------------------------------------------
        // 3) Null/empty path → should log an error and return null
        // -------------------------------------------------
        definer.setPath(null);
        assertNull(definer.getPropertyValue());
        // Verify that the protected addError method was invoked with the expected message
        Mockito.verify(definer).addError("The \"path\" property must be set.");
    }
}
