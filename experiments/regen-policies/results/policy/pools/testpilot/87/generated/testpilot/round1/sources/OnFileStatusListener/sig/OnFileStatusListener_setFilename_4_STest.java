package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnFileStatusListener#setFilename(String)}.
 * The test verifies that the internal state (filename, file and outputStream)
 * is correctly updated when a valid filename is supplied and when {@code null}
 * is supplied.
 */
public class OnFileStatusListener_setFilename_4_STest {

    @Test
    public void testSetFilename() throws Exception {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // -----------------------------------------------------------------
        // 1. Set a valid temporary filename and verify internal fields
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-status-test", ".log");
        // Ensure the file is deleted on JVM exit (in case the test fails)
        tempFile.deleteOnExit();

        String path = tempFile.getAbsolutePath();
        listener.setFilename(path);

        // Use reflection to access the private fields
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        Field outputStreamField = OnFileStatusListener.class.getDeclaredField("outputStream");

        filenameField.setAccessible(true);
        fileField.setAccessible(true);
        outputStreamField.setAccessible(true);

        // Verify that the fields have been set correctly
        assertEquals("Filename field should match the supplied path", path,
                (String) filenameField.get(listener));

        File internalFile = (File) fileField.get(listener);
        assertNotNull("File field should not be null after setting a filename", internalFile);
        assertEquals("File field should point to the same path as supplied", path,
                internalFile.getAbsolutePath());

        PrintStream ps = (PrintStream) outputStreamField.get(listener);
        assertNotNull("outputStream should be non‑null after setting a valid filename", ps);

        // Write a test message and ensure it ends up in the file
        String testMessage = "OnFileStatusListener test message";
        listener.addInfo(testMessage);
        ps.flush(); // make sure data is written

        // Verify the content was written
        String fileContent = new String(java.nio.file.Files.readAllBytes(tempFile.toPath()));
        assertTrue("File should contain the test message", fileContent.contains(testMessage));

        // -----------------------------------------------------------------
        // 2. Set filename to null and verify that fields are cleared
        // -----------------------------------------------------------------
        listener.setFilename(null);

        assertNull("Filename field should be null after setting null", filenameField.get(listener));
        assertNull("File field should be null after setting null", fileField.get(listener));
        assertNull("outputStream should be null after setting null", outputStreamField.get(listener));
    }
}
