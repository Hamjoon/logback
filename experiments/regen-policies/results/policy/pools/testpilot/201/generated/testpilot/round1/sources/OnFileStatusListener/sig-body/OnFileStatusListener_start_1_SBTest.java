package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@code start()} method of {@link OnFileStatusListener}.
 * The test covers both the default‑filename path (when {@code filename} is {@code null})
 * and a user‑provided filename.
 */
public class OnFileStatusListener_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a null filename results in creation of "status.txt"
        // -----------------------------------------------------------------
        OnFileStatusListener listener = new OnFileStatusListener();

        // Force the internal filename field to null (it may already be null,
        // but we make sure via reflection).
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        filenameField.set(listener, null);

        // Invoke start()
        listener.start();

        // The listener should have created a file named "status.txt" in the
        // current working directory.
        File defaultFile = new File("status.txt");
        assertTrue("Default file 'status.txt' should be created", defaultFile.exists());

        // Clean up the default file before the next part of the test.
        assertTrue("Unable to delete default file", defaultFile.delete());

        // -----------------------------------------------------------------
        // 2. Verify that a user‑provided filename is honoured.
        // -----------------------------------------------------------------
        // Create a temporary path that does not yet exist.
        Path tempPath = Files.createTempFile("logback-status-", ".log");
        Files.deleteIfExists(tempPath); // ensure start() creates it

        // Set the filename – use the public setter if present, otherwise fall back
        // to reflection (the setter is defined in the superclass).
        try {
            // The setter is defined in the superclass (OnPrintStreamStatusListener)
            // but is public, so we can invoke it via reflection to avoid compile‑time
            // dependency on the exact class hierarchy.
            OnFileStatusListener.class.getMethod("setFile", String.class)
                    .invoke(listener, tempPath.toString());
        } catch (NoSuchMethodException nsme) {
            // No public setter – set the field directly.
            filenameField.set(listener, tempPath.toString());
        }

        // Reset the listener state before starting again.
        listener.stop();

        // Invoke start() with the custom filename.
        listener.start();

        File customFile = tempPath.toFile();
        assertTrue("Custom file '" + tempPath + "' should be created", customFile.exists());

        // Clean up the custom file.
        assertTrue("Unable to delete custom file", customFile.delete());
    }
}
