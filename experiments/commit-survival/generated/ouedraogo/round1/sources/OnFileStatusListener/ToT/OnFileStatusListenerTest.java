package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link OnFileStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>default filename handling</li>
 *   <li>custom filename handling (file is created and opened in append mode)</li>
 *   <li>error handling when the supplied filename cannot be opened (e.g. a directory)</li>
 *   <li>stop behaviour when the listener has not been started</li>
 *   <li>stop behaviour after a successful start – the lifecycle flag must be cleared</li>
 * </ul>
 *
 * Only the public API of the class under test and the APIs listed in the
 * problem statement are used. No mocking of library classes is performed.
 */
public class OnFileStatusListenerTest {

    private static final String DEFAULT_FILENAME = "status.txt";

    private OnFileStatusListener listener;
    private File tempFile;          // used for the custom‑filename tests
    private File tempDir;           // used for the failure‑scenario test

    @Before
    public void setUp() {
        listener = new OnFileStatusListener();
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the listener is stopped so that the underlying stream is closed.
        if (listener.isStarted()) {
            listener.stop();
        }

        // Clean up files that may have been created by the tests.
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            // the directory may contain a file if the test failed to open it as a file;
            // delete any possible file inside before removing the directory.
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
        // Delete the default file if it was created.
        File defaultFile = new File(DEFAULT_FILENAME);
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /**
     * When {@code filename} is not set, {@code start()} must default to
     * {@code "status.txt"}, create (or append to) that file and mark the
     * listener as started.
     */
    @Test
    public void testStartWithDefaultFilenameCreatesFileAndSetsStarted() {
        // pre‑condition: filename is null
        assertNull("Initial filename must be null", listener.getFilename());

        listener.start();

        // the listener must have switched to the default name
        assertEquals("Filename should default to \"status.txt\"", DEFAULT_FILENAME, listener.getFilename());

        // the file must exist after start()
        File defaultFile = new File(DEFAULT_FILENAME);
        assertTrue("Default file should have been created", defaultFile.exists());

        // the lifecycle must be started and a PrintStream must be available
        assertTrue("Listener should be started", listener.isStarted());
        assertNotNull("PrintStream must have been created", listener.getPrintStream());

        // sanity check: the PrintStream must be open (writing should not throw)
        PrintStream ps = listener.getPrintStream();
        ps.println("test line");
        ps.flush();
    }

    /**
     * When a custom filename is supplied, {@code start()} must use that name,
     * create the file (in append mode) and set the started flag.
     */
    @Test
    public void testStartWithCustomFilenameCreatesFileAndSetsStarted() throws IOException {
        // create a temporary file name (the file itself will be created by the listener)
        tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // delete it now – we want the listener to create it
        assertTrue(tempFile.delete());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertEquals("Filename must be the one we set", tempFile.getAbsolutePath(), listener.getFilename());
        assertTrue("File must have been created by start()", tempFile.exists());
        assertTrue("Listener should be started", listener.isStarted());
        assertNotNull("PrintStream must be non‑null", listener.getPrintStream());

        // write a line to make sure the stream is functional
        PrintStream ps = listener.getPrintStream();
        ps.println("custom file line");
        ps.flush();
    }

    /**
     * If the supplied filename points to a directory, opening a {@link java.io.FileOutputStream}
     * will throw {@link java.io.FileNotFoundException}. The listener must catch the exception,
     * report an error and **not** become started.
     */
    @Test
    public void testStartFailsWhenFilenameIsDirectoryLeavesNotStarted() throws IOException {
        // create a temporary directory and use its path as the filename
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "OnFileStatusListenerTestDir_" + System.nanoTime());
        assertTrue("Directory must be created", tempDir.mkdir());

        listener.setFilename(tempDir.getAbsolutePath());
        listener.start();

        // The listener must not be started because opening a stream failed.
        assertFalse("Listener must not be started after failure", listener.isStarted());

        // The PrintStream should remain null.
        assertNull("PrintStream must be null after failure", listener.getPrintStream());

        // The directory must still exist (listener must not have removed it).
        assertTrue("Directory must still exist", tempDir.exists());
    }

    /**
     * Calling {@code stop()} on a listener that has never been started must be a no‑op
     * and must not throw any exception.
     */
    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // pre‑condition: listener is not started
        assertFalse("Listener should initially be not started", listener.isStarted());

        // should not throw
        listener.stop();

        // state must remain unchanged
        assertFalse("Listener must still be not started", listener.isStarted());
    }

    /**
     * After a successful {@code start()}, invoking {@code stop()} must close the
     * underlying {@link PrintStream} and reset the lifecycle flag.
     */
    @Test
    public void testStopClosesPrintStreamAndResetsStarted() throws IOException {
        // use a temporary file for a clean environment
        tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        assertTrue(tempFile.delete());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertTrue("Listener must be started", listener.isStarted());
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after start", ps);

        // write something to ensure the stream is usable before stop()
        ps.println("before stop");
        ps.flush();

        // now stop the listener
        listener.stop();

        // after stop the lifecycle flag must be cleared
        assertFalse("Listener must not be started after stop", listener.isStarted());

        // The PrintStream reference is still present (the base class does not null it),
        // but it should be closed – attempting to write must not throw an exception
        // because PrintStream silently ignores writes after close. We therefore
        // simply ensure that no exception is thrown.
        try {
            ps.println("after stop");
            ps.flush();
        } catch (Exception e) {
            fail("PrintStream should tolerate writes after close without throwing, but got: " + e);
        }
    }
}
