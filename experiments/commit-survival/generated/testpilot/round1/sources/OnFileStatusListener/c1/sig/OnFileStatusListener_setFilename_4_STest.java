package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link OnFileStatusListener#setFilename(String)}.
 */
public class OnFileStatusListener_setFilename_4_STest {

    @Test
    public void testSetFilename() throws Exception {
        // 1. create a temporary file (it will be deleted on exit)
        Path tempPath = Files.createTempFile("onfilelistener-test", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // 2. instantiate the listener and set the filename
        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(tempFile.getAbsolutePath());

        // 3. verify the private field 'filename' was set correctly
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        String actualFilename = (String) filenameField.get(listener);
        assertEquals("Filename field should be set to the supplied path", tempFile.getAbsolutePath(), actualFilename);

        // 4. verify the private field 'file' was set correctly
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        fileField.setAccessible(true);
        File actualFile = (File) fileField.get(listener);
        assertEquals("File field should reference the supplied file", tempFile.getAbsolutePath(), actualFile.getAbsolutePath());

        // 5. write a status message and ensure it ends up in the file
        String testMessage = "JUnit‑test‑message";
        listener.addStatusEvent(new InfoStatus(testMessage, this));

        // 6. close the listener to flush/close the underlying PrintStream
        listener.stop();

        // 7. read the file content and assert the message is present
        String fileContent = new String(Files.readAllBytes(tempPath));
        assertTrue("The file should contain the logged message", fileContent.contains(testMessage));
    }
}
