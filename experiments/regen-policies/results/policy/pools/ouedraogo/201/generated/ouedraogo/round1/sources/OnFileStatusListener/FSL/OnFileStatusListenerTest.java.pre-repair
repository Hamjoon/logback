package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class OnFileStatusListenerTest {

    private OnFileStatusListener listener;
    private Path tempFile;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        listener = new OnFileStatusListener();
        // a clean temporary file for the happy‑path tests
        tempFile = Files.createTempFile("onfilestatuslistener", ".log");
        // a temporary directory that will be used to provoke FileNotFoundException
        tempDir = Files.createTempDirectory("onfilestatuslistener-dir");
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the listener is stopped so the underlying stream is closed
        if (listener.isStarted()) {
            listener.stop();
        }
        // Delete the temporary file if it exists
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
        // Delete the temporary directory (must be empty)
        if (tempDir != null) {
            Files.deleteIfExists(tempDir);
        }
        // Remove the default file created by the listener when no filename is set
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /**
     * Verify that when no filename is supplied, the listener defaults
     * to "status.txt", creates the file and reports itself as started.
     */
    @Test
    public void testStartWithDefaultFilename() {
        assertNull("filename should be null before start", listener.getFilename());

        listener.start();

        assertTrue("listener should be started", listener.isStarted());
        assertEquals("default filename should be used", "status.txt", listener.getFilename());

        // The default file must exist after start()
        File defaultFile = new File("status.txt");
        assertTrue("default status file must be created", defaultFile.exists());

        // The PrintStream returned by the protected getter must be non‑null
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should be initialised", ps);
        assertFalse("PrintStream should be open (no error flag)", ps.checkError());
    }

    /**
     * Verify that an explicit filename is honoured, the file is created,
     * and the listener reports the same filename back.
     */
    @Test
    public void testStartWithExplicitFilename() {
        listener.setFilename(tempFile.toString());

        listener.start();

        assertTrue("listener should be started", listener.isStarted());
        assertEquals("explicit filename must be retained",
                tempFile.toString(), listener.getFilename());

        // The file must exist (it is created in append mode)
        assertTrue("explicit file must exist after start", Files.isRegularFile(tempFile));

        // The PrintStream must be ready for writing
        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps);
        assertFalse(ps.checkError());

        // Write a simple line and flush – this also proves that the stream is functional
        ps.println("test line");
        ps.flush();
    }

    /**
     * Verify that the listener gracefully handles a situation where the
     * file cannot be opened (e.g., the path points to a directory). In this
     * case the listener must not become started and the internal PrintStream
     * must stay {@code null}.
     */
    @Test
    public void testStartWithUnopenableFile() {
        // Point to a directory – FileOutputStream will throw FileNotFoundException
        listener.setFilename(tempDir.toString());

        listener.start();

        assertFalse("listener must NOT be started when file cannot be opened", listener.isStarted());
        assertEquals("filename must remain the directory path we set", tempDir.toString(), listener.getFilename());

        // The protected getter should return null because the stream was never created
        assertNull("PrintStream must be null on start failure", listener.getPrintStream());
    }

    /**
     * Verify that calling {@code stop()} on a listener that has never been
     * started is a no‑op (does not throw and leaves the internal state unchanged).
     */
    @Test
    public void testStopWhenNotStarted() {
        // Ensure the listener is in the initial state
        assertFalse("listener should not be started initially", listener.isStarted());

        // This should simply return without exceptions
        listener.stop();

        // State must still be not started
        assertFalse("listener must remain not started after stop()", listener.isStarted());
    }

    /**
     * Verify that after a successful start, {@code stop()} closes the underlying
     * PrintStream and marks the listener as not started.
     */
    @Test
    public void testStopAfterSuccessfulStart() {
        listener.setFilename(tempFile.toString());
        listener.start();

        assertTrue("listener must be started before stop", listener.isStarted());
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null before stop", ps);
        assertFalse("PrintStream must be open before stop", ps.checkError());

        listener.stop();

        assertFalse("listener must be stopped", listener.isStarted());

        // After close, PrintStream's error flag is set when we try to write
        ps.println("should fail");
        ps.flush();
        assertTrue("PrintStream should report an error after being closed", ps.checkError());
    }

    /**
     * Simple getter / setter sanity check for {@code filename}.
     */
    @Test
    public void testGetterSetterFilename() {
        String custom = "mycustom.log";
        listener.setFilename(custom);
        assertEquals("setter must store the value", custom, listener.getFilename());

        // Changing the value again must be reflected
        listener.setFilename("another.log");
        assertEquals("setter must overwrite previous value", "another.log", listener.getFilename());
    }

    /**
     * Ensure that the protected {@code getPrintStream()} method returns the same
     * instance that was created during {@code start()}.
     */
    @Test
    public void testGetPrintStreamConsistency() {
        listener.setFilename(tempFile.toString());
        listener.start();

        PrintStream first = listener.getPrintStream();
        assertNotNull(first);

        // The listener does not expose any method that would replace the stream,
        // so repeated calls must return the identical object.
        PrintStream second = listener.getPrintStream();
        assertSame("multiple calls must return the same PrintStream instance", first, second);
    }
}
