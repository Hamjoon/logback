package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.List;

/**
 * Tests the {@link OnFileStatusListener#start()} method.
 */
public class OnFileStatusListener_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // Ensure the internal filename field is null so the default logic is exercised
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        filenameField.set(listener, null);

        // Invoke the method under test
        listener.start();

        // 1. The listener should be marked as started
        assertTrue("Listener should be started", listener.isStarted());

        // 2. The filename should have been defaulted to "status.txt"
        String filename = (String) filenameField.get(listener);
        assertEquals("Default filename should be \"status.txt\"", "status.txt", filename);

        // 3. The internal PrintStream (ps) must be non‑null
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream ps = (PrintStream) psField.get(listener);
        assertNotNull("PrintStream should be initialised", ps);

        // 4. Write a test message via the listener and verify it ends up in the file
        String testMessage = "OnFileStatusListener_start_1_SBTest message";
        listener.addInfo(testMessage);

        // Stop the listener to ensure the PrintStream is flushed and closed
        listener.stop();

        File statusFile = new File(filename);
        assertTrue("Status file should have been created", statusFile.exists());

        List<String> lines = Files.readAllLines(statusFile.toPath());
        assertThat("File should contain the logged message", lines,
                Matchers.hasItem(Matchers.containsString(testMessage)));

        // Clean up the file created during the test
        assertTrue("Cleanup of status file should succeed", statusFile.delete());
    }
}
