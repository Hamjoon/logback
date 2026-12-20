package ch.qos.logback.core.status;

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
        // a temporary file that will be used in tests that need a writable file
        tempFile = Files.createTempFile("OnFileStatusListenerTest", ".log");
        // a temporary directory that will be used to provoke a FileNotFoundException
        tempDir = Files.createTempDirectory("OnFileStatusListenerTestDir");
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the listener is stopped so the file handle is released
        if (listener.isStarted()) {
            listener.stop();
        }
        // Clean up temporary resources
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    /**
     * Verify that when no filename is supplied the listener defaults to
     * {@code status.txt}, creates a PrintStream and reports that it has started.
     */
    @Test
    public void testStartWithNullFilenameDefaultsToStatusTxt() {
        // pre‑condition: filename is null
        assertNull("Filename should be null before start()", listener.getFilename());

        // start the listener – this should set the default filename
        listener.start();

        assertEquals("Default filename should be 'status.txt'",
                "status.txt", listener.getFilename());

        // a PrintStream must have been created
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should be created after start()", ps);

        // LifeCycle flag must be true
        assertTrue("Listener should be marked as started", listener.isStarted());

        // stop to clean up the file handle
        listener.stop();
        assertFalse("Listener should be stopped", listener.isStarted());
    }

    /**
     * Verify that a user‑supplied filename is honoured, that the file is created
     * (or appended to) and that the listener reports a started state.
     */
    @Test
    public void testStartWithCustomFilenameCreatesFileAndPrintStream() throws IOException {
        // Use the temporary file created in setUp()
        String customPath = tempFile.toAbsolutePath().toString();
        listener.setFilename(customPath);

        // The file should exist after start (the FileOutputStream opens it with append=true)
        listener.start();

        assertEquals("Filename should be the one that was set", customPath, listener.getFilename());

        // Verify the file exists on disk
        File f = new File(customPath);
        assertTrue("File should exist after start()", f.exists());

        // Verify we have a non‑null PrintStream
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should not be null after start()", ps);

        // Verify the LifeCycle state
        assertTrue("Listener should be started", listener.isStarted());

        // Write a line through the PrintStream and ensure it appears in the file
        String testLine = "OnFileStatusListenerTest line";
        ps.println(testLine);
        ps.flush();

        // Read the file content to confirm the line was written
        String content = new String(Files.readAllBytes(tempFile));
        assertTrue("File content should contain the written line", content.contains(testLine));

        // Clean up
        listener.stop();
        assertFalse("Listener should be stopped", listener.isStarted());
    }

    /**
     * Verify that when the supplied filename cannot be opened (e.g. points to a directory)
     * the listener does not start and no PrintStream is created.
     */
    @Test
    public void testStartWithInvalidFilenameDoesNotStart() {
        // Point the filename to an existing directory – opening a FileOutputStream on a directory fails
        String invalidPath = tempDir.toAbsolutePath().toString();
        listener.setFilename(invalidPath);

        // Attempt to start – this should catch FileNotFoundException internally
        listener.start();

        // Listener must not be marked as started
        assertFalse("Listener should not be started when file cannot be opened", listener.isStarted());

        // PrintStream must remain null
        assertNull("PrintStream must be null when start fails", listener.getPrintStream());

        // The filename should remain the one we set (no defaulting)
        assertEquals("Filename should stay as the invalid path we supplied", invalidPath, listener.getFilename());
    }

    /**
     * Verify that calling {@code stop()} when the listener has not been started is a no‑op
     * and does not throw an exception.
     */
    @Test
    public void testStopWhenNotStartedIsNoOp() {
        // Ensure the listener is not started
        assertFalse("Pre‑condition: listener must not be started", listener.isStarted());

        // Calling stop should not change state or throw
        listener.stop();

        // Still not started
        assertFalse("Listener should still be not started after stop()", listener.isStarted());

        // PrintStream must still be null
        assertNull("PrintStream must remain null when stop is called before start", listener.getPrintStream());
    }

    /**
     * Verify that after a successful start, calling {@code stop()} closes the underlying
     * PrintStream and resets the LifeCycle flag.
     */
    @Test
    public void testStopClosesPrintStreamAndResetsState() throws IOException {
        // Use a temporary file as the target
        listener.setFilename(tempFile.toAbsolutePath().toString());
        listener.start();

        assertTrue("Listener must be started before stop()", listener.isStarted());

        PrintStream psBeforeStop = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null before stop()", psBeforeStop);

        // Stop the listener
        listener.stop();

        assertFalse("Listener must be stopped after stop()", listener.isStarted());

        // After stop the PrintStream reference is still kept (field is not nulled) but it should be closed.
        // Attempting to write to a closed PrintStream results in an IOException wrapped in an unchecked exception.
        // We verify that an IOException is thrown when we try to write.
        try {
            psBeforeStop.println("should fail");
            psBeforeStop.flush();
            fail("Writing to a closed PrintStream should cause an IOException");
        } catch (Exception e) {
            // The exact exception type can vary (IOException wrapped in UncheckedIOException or
            // a generic IOException). We only assert that an exception is thrown.
            assertTrue("Exception should be caused by a closed stream", e.getCause() instanceof IOException
                    || e instanceof IOException);
        }

        // A second start should recreate a functional PrintStream
        listener.start();
        assertTrue("Listener must be started again after restart", listener.isStarted());
        PrintStream psAfterRestart = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after restart", psAfterRestart);
        assertNotSame("A new PrintStream instance should be created after restart", psBeforeStop, psAfterRestart);
    }

    /**
     * Simple getter / setter sanity check for the filename property.
     */
    @Test
    public void testFilenameGetterSetter() {
        String name = "myStatusFile.log";
        listener.setFilename(name);
        assertEquals("Getter should return the value set by the setter", name, listener.getFilename());
    }

    /**
     * Verify that {@code getPrintStream()} returns the same instance that was created
     * during {@code start()}.
     */
    @Test
    public void testGetPrintStreamReturnsSameInstance() {
        listener.setFilename(tempFile.toAbsolutePath().toString());
        listener.start();

        PrintStream first = listener.getPrintStream();
        assertNotNull("PrintStream must be created", first);

        // Call the method again – it should return the identical instance
        PrintStream second = listener.getPrintStream();
        assertSame("Subsequent calls must return the same PrintStream instance", first, second);
    }
}
