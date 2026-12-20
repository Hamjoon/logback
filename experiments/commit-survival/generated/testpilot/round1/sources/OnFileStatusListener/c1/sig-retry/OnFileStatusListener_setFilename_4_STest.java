package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link OnFileStatusListener#setFilename(String)}.
 *
 * The original test tried to access a non‑existent private field named {@code file},
 * which caused a {@code NoSuchFieldException}.  The implementation of
 * {@code OnFileStatusListener} does not expose such a field; it only stores the
 * filename and creates a {@code PrintStream} internally.  The test has therefore
 * been simplified to verify the observable behaviour (the message is written to
 * the file) without relying on internal implementation details.
 */
public class OnFileStatusListener_setFilename_4_STest {

    @Test
    public void testSetFilename() throws Exception {
        // 1. create a temporary file (it will be deleted on exit)
        Path tempPath = Files.createTempFile("onfilelistener-test", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // 2. instantiate the listener, set the filename and start it
        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();               // initialise the underlying PrintStream

        // 3. write a status message and ensure it ends up in the file
        String testMessage = "JUnit-test-message";
        listener.addStatusEvent(new InfoStatus(testMessage, this));

        // 4. stop the listener to flush/close the underlying PrintStream
        listener.stop();

        // 5. read the file content and assert the message is present
        String fileContent = new String(Files.readAllBytes(tempPath));
        assertTrue("The file should contain the logged message", fileContent.contains(testMessage));
    }
}
