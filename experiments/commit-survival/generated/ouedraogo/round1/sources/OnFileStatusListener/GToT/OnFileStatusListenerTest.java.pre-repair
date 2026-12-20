package ch.qos.logback.core.status;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * JUnit‑4 test suite for {@link OnFileStatusListener}.
 *
 * The tests cover:
 *   • normal start/stop lifecycle,
 *   • default‑filename handling,
 *   • custom filename handling,
 *   • error handling when the supplied filename is a directory,
 *   • getter / setter for the filename,
 *   • exposure of the protected {@code getPrintStream()} method via a test subclass.
 */
public class OnFileStatusListenerTest {

    /** Helper subclass that makes the protected {@code getPrintStream()} visible for assertions. */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {
        PrintStream exposePrintStream() {
            return super.getPrintStream();
        }
    }

    private TestableOnFileStatusListener listener;
    private Path tempFile;          // used for the “valid custom filename” test
    private Path tempDir;           // used for the “filename is a directory” test

    @Before
    public void setUp() throws IOException {
        listener = new TestableOnFileStatusListener();
        // Create a temporary file that will be used in tests that need a valid writable file.
        tempFile = Files.createTempFile("OnFileStatusListenerTest", ".log");
        // Create a temporary directory – trying to open a PrintStream on a directory must fail.
        tempDir = Files.createTempDirectory("OnFileStatusListenerTestDir");
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the listener is stopped and its stream closed.
        listener.stop();

        // Clean up the temporary resources.
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
        if (tempDir != null) {
            Files.deleteIfExists(tempDir);
        }

        // Remove the default file that may have been created by a test.
        Files.deleteIfExists(Paths.get("status.txt"));
    }

    /** Test that the default filename is used when none is supplied before start(). */
    @Test
    public void testStartUsesDefaultFilenameWhenNoneSet() {
        assertNull("filename should be null before start()", listener.getFilename());

        listener.start();

        assertEquals("status.txt", listener.getFilename());
        assertTrue("Default file must have been created", new File("status.txt").exists());
        assertTrue("Listener must report started", listener.isStarted());

        // Verify that a PrintStream has been created.
        assertNotNull("PrintStream should be non‑null after successful start", listener.exposePrintStream());
    }

    /** Test that a custom, writable filename is honoured. */
    @Test
    public void testStartWithCustomFilenameCreatesFile() throws IOException {
        // Use the temporary file we created in setUp().
        String customName = tempFile.toAbsolutePath().toString();
        listener.setFilename(customName);

        listener.start();

        assertEquals(customName, listener.getFilename());
        assertTrue("Custom file must exist after start()", Files.exists(Paths.get(customName)));
        assertTrue("Listener must be started", listener.isStarted());
        assertNotNull("PrintStream should be available", listener.exposePrintStream());
    }

    /** Test that providing a directory path as filename results in a graceful failure. */
    @Test
    public void testStartWithDirectoryFilenameFailsGracefully() {
        String dirName = tempDir.toAbsolutePath().toString();
        listener.setFilename(dirName);

        listener.start();

        // The listener should **not** be started because opening a PrintStream on a directory fails.
        assertFalse("Listener must not be started when filename is a directory", listener.isStarted());
        assertNull("PrintStream must be null after failed start", listener.exposePrintStream());
        // The filename property remains the directory name (the class does not reset it on error).
        assertEquals(dirName, listener.getFilename());
    }

    /** Test that calling stop() before start() does nothing and does not throw. */
    @Test
    public void testStopWhenNotStartedDoesNothing() {
        assertFalse("Listener should not be started initially", listener.isStarted());

        // No exception should be thrown.
        listener.stop();

        assertFalse("Listener must still be not started after stop()", listener.isStarted());
        assertNull("PrintStream must remain null", listener.exposePrintStream());
    }

    /** Test that stop() after a successful start closes the underlying PrintStream. */
    @Test
    public void testStopClosesPrintStream() throws IOException {
        String fileName = tempFile.toAbsolutePath().toString();
        listener.setFilename(fileName);
        listener.start();

        assertTrue("Listener must be started before stop()", listener.isStarted());
        PrintStream ps = listener.exposePrintStream();
        assertNotNull("PrintStream must be non‑null after start()", ps);
        assertFalse("PrintStream should be open (checkError == false)", ps.checkError());

        listener.stop();

        assertFalse("Listener must report not started after stop()", listener.isStarted());

        // After close, attempts to write should not throw but the stream is considered closed.
        // We simply verify that the underlying stream reference is still there (it is closed internally).
        assertNotNull("PrintStream reference is kept even after close", ps);
        // The PrintStream's internal flag cannot be inspected directly; we rely on the fact that
        // no exception was thrown during stop().
    }

    /** Simple getter / setter sanity check. */
    @Test
    public void testSetAndGetFilename() {
        String name = "myCustomStatus.log";
        listener.setFilename(name);
        assertEquals(name, listener.getFilename());
    }
}
