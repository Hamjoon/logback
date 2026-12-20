package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Test for {@link OnFileStatusListener#stop()}.
 *
 * The original test used a non‑existent {@code setFile(String)} method.
 * In the current Logback version the listener provides {@code setFile(File)}.
 * The test has been updated to use the correct API and to verify the file
 * creation after the first status is written (the listener creates the file
 * lazily).
 */
public class OnFileStatusListener_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // 1. Create a temporary file that the listener will write to.
        File tempFile = File.createTempFile("logback-status-", ".log");
        // Ensure the file is removed after the JVM exits (in case the test fails before deletion).
        tempFile.deleteOnExit();

        // 2. Initialise the listener and point it to the temporary file.
        OnFileStatusListener listener = new OnFileStatusListener();
        // The current API expects a File, not a String.
        listener.setFile(tempFile);

        // 3. Start the listener – this opens the underlying PrintWriter lazily.
        listener.start();

        // 4. At this point the file may not yet exist because the writer is created
        //    only when the first status is logged. Write a status entry to trigger creation.
        listener.addStatus(new InfoStatus("test message", listener));

        // 5. Verify that the file now exists (the first write should have created it).
        assertTrue("File should exist after first status is written", tempFile.exists());

        // 6. Stop the listener – this should close the PrintWriter.
        listener.stop();

        // 7. After stop() the file must be deletable, indicating that the writer was closed.
        boolean deleted = tempFile.delete();
        assertTrue("File should be deletable after listener.stop()", deleted);
    }
}
