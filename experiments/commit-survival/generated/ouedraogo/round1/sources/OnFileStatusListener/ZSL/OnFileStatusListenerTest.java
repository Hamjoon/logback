package ch.qos.logback.core.status;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.Assert.*;

public class OnFileStatusListenerTest {

    private OnFileStatusListener listener;
    private File tempFile;

    @Before
    public void setUp() {
        listener = new OnFileStatusListener();
    }

    @After
    public void tearDown() {
        // Ensure the listener is stopped and the temporary file (if any) is removed
        if (listener.isStarted()) {
            listener.stop();
        }
        if (tempFile != null && tempFile.exists()) {
            // The file may be open on some platforms; attempt to delete after stopping the listener
            tempFile.delete();
        }
        // Clean up the default file that may have been created by the default‑filename test
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /**
     * Verify that when no filename is set, {@code start()} assigns the default
     * name {@code "status.txt"} and creates a writable file.
     */
    @Test
    public void testDefaultFilenameIsSetAndFileCreated() throws IOException {
        assertNull("filename should be null before start", listener.getFilename());

        listener.start();

        assertEquals("Default filename should be set", "status.txt", listener.getFilename());
        assertTrue("Listener should be reported as started", listener.isStarted());

        File defaultFile = new File("status.txt");
        assertTrue("File \"status.txt\" should exist after start", defaultFile.exists());
        assertTrue("File \"status.txt\" should be writable", defaultFile.canWrite());

        // Write something through the listener's PrintStream and verify it ends up in the file
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must not be null after start", ps);
        String testMessage = "JUnit test line";
        ps.println(testMessage);
        ps.flush();

        // Read back the file content
        String content = new java.util.Scanner(defaultFile).useDelimiter("\\A").next();
        assertTrue("File should contain the test message", content.contains(testMessage));
    }

    /**
     * Verify that a user supplied filename is honoured and that the file is created.
     */
    @Test
    public void testCustomFilenameIsUsed() throws IOException {
        tempFile = File.createTempFile("onfilestatuslistener", ".log");
        // Delete the empty file so that the listener will create it anew (append mode)
        assertTrue("Temp file should be deleted before start", tempFile.delete());

        listener.setFilename(tempFile.getAbsolutePath());
        assertEquals("Getter must return the value set via setter", tempFile.getAbsolutePath(), listener.getFilename());

        listener.start();

        assertTrue("Listener should be started", listener.isStarted());
        assertEquals("Filename after start must be unchanged", tempFile.getAbsolutePath(), listener.getFilename());

        // The file must now exist
        assertTrue("The custom file must exist after start", tempFile.exists());

        // Verify that the PrintStream writes to the custom file
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after start", ps);
        String payload = "custom file test";
        ps.println(payload);
        ps.flush();

        String fileContent = new java.util.Scanner(tempFile).useDelimiter("\\A").next();
        assertTrue("Custom file must contain the written payload", fileContent.contains(payload));
    }

    /**
     * Ensure that {@code stop()} resets the lifecycle state and closes the underlying stream.
     */
    @Test
    public void testStopClosesPrintStreamAndLifecycle() throws IOException {
        // Use a temporary file so we can safely delete it after the stream is closed
        tempFile = File.createTempFile("onfilestatuslistener-stop", ".txt");
        assertTrue("Delete temp file before start", tempFile.delete());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertTrue("Listener must be started before stop", listener.isStarted());
        PrintStream psBeforeStop = listener.getPrintStream();
        assertNotNull("PrintStream must be available before stop", psBeforeStop);
        assertFalse("PrintStream should be open (not closed) before stop", psBeforeStop.checkError());

        listener.stop();

        assertFalse("Listener must report not started after stop", listener.isStarted());

        // Attempt to write after stop – the underlying stream is closed, so an IOException is expected.
        // PrintStream does not throw on write after close, but we can check the underlying FileOutputStream
        // via reflection to ensure it is closed. Simpler: verify that the file can be deleted now.
        assertTrue("File should be deletable after the listener has been stopped", tempFile.delete());
    }

    /**
     * Simple getter / setter sanity check.
     */
    @Test
    public void testSetAndGetFilename() {
        String path = "some/relative/path.txt";
        listener.setFilename(path);
        assertEquals("Getter must return the value set by setter", path, listener.getFilename());
    }

    /**
     * When the supplied filename points to a non‑creatable location,
     * {@code start()} must not mark the listener as started.
     */
    @Test
    public void testStartFailsWhenFileCannotBeCreated() {
        // Construct a filename that is very unlikely to be creatable (e.g., a directory path)
        String impossiblePath;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            impossiblePath = "Z:\\this\\path\\does\\not\\exist\\file.txt";
        } else {
            impossiblePath = "/this/path/does/not/exist/file.txt";
        }

        listener.setFilename(impossiblePath);
        listener.start();

        assertFalse("Listener must not be started when file cannot be created", listener.isStarted());
        // The filename should remain the one we set (the implementation does not change it on error)
        assertEquals("Filename should stay unchanged after failed start", impossiblePath, listener.getFilename());
    }
}
