package ch.qos.logback.core.status;

import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Unit tests for {@link OnFileStatusListener}.
 *
 * The tests verify:
 * <ul>
 *   <li>Default filename handling when no filename is set.</li>
 *   <li>Custom filename handling – file creation and listener start state.</li>
 *   <li>Behaviour when the supplied filename cannot be opened (e.g., a directory).</li>
 *   <li>Correct lifecycle handling of {@code start()} and {@code stop()}.</li>
 * </ul>
 */
public class OnFileStatusListenerTest {

    private static final String DEFAULT_FILENAME = "status.txt";

    /**
     * Helper that deletes a file if it exists.
     */
    private void deleteIfExists(File f) {
        if (f != null && f.exists()) {
            // ignore result – test cleanup should not fail the test
            f.delete();
        }
    }

    /**
     * Clean up any files created by the tests.
     */
    @After
    public void tearDown() {
        deleteIfExists(new File(DEFAULT_FILENAME));
    }

    /**
     * When no filename is set, {@code start()} should default to "status.txt",
     * create the file, and mark the listener as started.
     */
    @Test
    public void testDefaultFilenameIsUsedWhenNoneProvided() throws IOException {
        OnFileStatusListener listener = new OnFileStatusListener();

        // pre‑condition: filename is null
        assertNull("Filename should be null before start()", listener.getFilename());

        // invoke start()
        listener.start();

        // post‑condition: default filename is set
        assertEquals("Default filename should be used", DEFAULT_FILENAME, listener.getFilename());

        // the file must exist on disk
        File f = new File(DEFAULT_FILENAME);
        assertTrue("Default file should have been created", f.isFile());

        // listener must be started and have a non‑null PrintStream
        assertTrue("Listener should be started", listener.isStarted());
        assertNotNull("PrintStream should be initialized", listener.getPrintStream());

        // cleanup
        listener.stop();
        deleteIfExists(f);
    }

    /**
     * When a custom, writable filename is supplied, {@code start()} must create
     * the file (if it does not exist) and start the listener.
     */
    @Test
    public void testCustomFilenameCreatesFileAndStartsListener() throws IOException {
        // create a temporary file path and delete the file so that start() will create it
        Path tempPath = Files.createTempFile("onfile-status-", ".log");
        File tempFile = tempPath.toFile();
        assertTrue("Temp file should exist initially", tempFile.isFile());
        assertTrue("Delete temp file to let listener create it", tempFile.delete());

        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(tempFile.getAbsolutePath());

        // start the listener
        listener.start();

        // verify that the filename was honoured
        assertEquals("Custom filename should be retained", tempFile.getAbsolutePath(), listener.getFilename());

        // the file must now exist
        assertTrue("Custom file should have been created by listener", tempFile.isFile());

        // listener must be started and expose a PrintStream
        assertTrue("Listener should be started", listener.isStarted());
        assertNotNull("PrintStream should be non‑null after start", listener.getPrintStream());

        // stop and clean up
        listener.stop();
        deleteIfExists(tempFile);
    }

    /**
     * Supplying a directory (instead of a regular file) as the filename causes
     * {@code FileOutputStream} to throw {@link java.io.FileNotFoundException}.
     * In this situation the listener must not become started and the PrintStream
     * must remain {@code null}.
     */
    @Test
    public void testStartFailsWhenFilenameIsADirectory() throws IOException {
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("onfile-dir-");
        File dir = tempDir.toFile();
        assertTrue("Temp directory should exist", dir.isDirectory());

        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(dir.getAbsolutePath());

        // attempt to start – should fail silently (no exception propagated)
        listener.start();

        // listener must NOT be started
        assertFalse("Listener must not be started after failure", listener.isStarted());

        // PrintStream should remain null because super.start() was never invoked
        assertNull("PrintStream should be null when start fails", listener.getPrintStream());

        // clean up the temporary directory
        dir.delete();
    }

    /**
     * Calling {@code stop()} on a started listener must close the underlying
     * {@link java.io.PrintStream} and transition the lifecycle to the stopped state.
     */
    @Test
    public void testStopClosesPrintStreamAndUpdatesLifecycle() throws IOException {
        // Use a temporary file to avoid interfering with other tests
        Path tempPath = Files.createTempFile("onfile-stop-", ".log");
        File tempFile = tempPath.toFile();
        tempFile.delete(); // let listener create it

        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertTrue("Listener should be started before stop()", listener.isStarted());
        assertNotNull("PrintStream must be non‑null before stop()", listener.getPrintStream());

        // invoke stop()
        listener.stop();

        // after stop the listener must report not started
        assertFalse("Listener should report not started after stop()", listener.isStarted());

        // The PrintStream is closed – attempts to write should not throw,
        // but the internal error flag should be set.
        // We can verify this via PrintStream.checkError()
        assertTrue("PrintStream should be in error state after close",
                listener.getPrintStream().checkError());

        // clean up
        deleteIfExists(tempFile);
    }

    /**
     * Calling {@code stop()} on a listener that has never been started must be a
     * no‑op and must not throw any exception.
     */
    @Test
    public void testStopWhenNotStartedDoesNothing() {
        OnFileStatusListener listener = new OnFileStatusListener();

        // listener has never been started
        assertFalse("Listener should initially be not started", listener.isStarted());

        // this should not throw
        listener.stop();

        // still not started
        assertFalse("Listener should remain not started after stop()", listener.isStarted());
    }
}
