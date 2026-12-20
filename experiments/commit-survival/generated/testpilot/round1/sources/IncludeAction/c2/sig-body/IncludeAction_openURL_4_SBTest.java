package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class IncludeAction_openURL_4_SBTest {

    @Test
    public void testOpenURL() throws IOException {
        // ----- Successful case -------------------------------------------------
        // Create a temporary file with known content.
        Path tempFile = Files.createTempFile("include-action-test", ".txt");
        Files.writeString(tempFile, "logback-test-content");
        tempFile.toFile().deleteOnExit();

        URL goodUrl = tempFile.toUri().toURL();

        IncludeAction action = new IncludeAction();

        // The method is package‑private, so we can call it directly from the same package.
        InputStream is = action.openURL(goodUrl);
        assertNotNull("openURL should return a non‑null InputStream for a readable URL", is);
        try (InputStream autoClose = is) {
            byte[] data = autoClose.readAllBytes();
            assertEquals("logback-test-content", new String(data));
        }

        // ----- Failure case ----------------------------------------------------
        // Point to a file that does not exist; openStream will throw a FileNotFoundException.
        File missingFile = new File("nonexistent-" + System.nanoTime() + ".txt");
        assertFalse("The test file must not exist", missingFile.exists());
        URL badUrl = missingFile.toURI().toURL();

        InputStream nullStream = action.openURL(badUrl);
        assertNull("openURL should return null when the URL cannot be opened", nullStream);
    }
}
