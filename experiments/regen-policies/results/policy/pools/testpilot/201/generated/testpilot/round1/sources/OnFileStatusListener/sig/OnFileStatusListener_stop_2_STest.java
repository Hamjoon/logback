package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Test for {@link OnFileStatusListener#stop()}.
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
        listener.setFile(tempFile.getAbsolutePath());

        // 3. Start the listener – this opens the underlying PrintWriter.
        listener.start();

        // 4. Verify that the file now exists (the start() call should have created it).
        assertTrue("File should exist after listener.start()", tempFile.exists());

        // 5. Write a status entry so that the writer is definitely used.
        listener.addStatus(new InfoStatus("test message", listener));

        // 6. Stop the listener – this should close the PrintWriter.
        listener.stop();

        // 7. After stop() the file must be deletable, indicating that the writer was closed.
        boolean deleted = tempFile.delete();
        assertTrue("File should be deletable after listener.stop()", deleted);
    }
}
