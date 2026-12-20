package ch.qos.logback.core.status;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class OnFileStatusListenerTest {

    private OnFileStatusListener listener;
    private File tempFile;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        listener = new OnFileStatusListener();

        // a regular temporary file – will be created by the test when needed
        tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // make sure it does not exist before the test runs (start() creates it)
        if (tempFile.exists()) {
            assertTrue(tempFile.delete());
        }

        // a temporary directory – used to provoke a FileNotFoundException
        tempDir = Files.createTempDirectory("OnFileStatusListenerTestDir").toFile();
    }

    @After
    public void tearDown() {
        // clean up files created by the tests
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            // the directory itself was never turned into a file, just delete it
            tempDir.delete();
        }
        // also delete the default file that may have been created
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /** 
     * Verify that when no filename is set, start() defaults to "status.txt",
     * creates the file, and provides a non‑null PrintStream.
     */
    @Test
    public void testStartUsesDefaultFilenameWhenNoneSet() {
        assertNull("filename should initially be null", listener.getFilename());

        listener.start();

        assertEquals("status.txt", listener.getFilename());

        File defaultFile = new File("status.txt");
        assertTrue("default file should have been created", defaultFile.exists());

        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should be initialized", ps);
        assertFalse("Listener should be marked as started", listener.isStarted() == false);

        // clean up for other tests
        listener.stop();
    }

    /** 
     * Verify that a user supplied filename is honoured and that the file is created.
     */
    @Test
    public void testStartWithExplicitFilenameCreatesFile() {
        listener.setFilename(tempFile.getAbsolutePath());
        assertEquals(tempFile.getAbsolutePath(), listener.getFilename());

        listener.start();

        assertTrue("The file supplied by the user should be created", tempFile.exists());

        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should be initialized when a valid filename is given", ps);
        assertTrue("Listener must be started", listener.isStarted());

        listener.stop();
    }

    /**
     * Simulate a failure to open the output file (by pointing to a directory).
     * The listener must not be started and it must report an error through the
     * StatusManager.
     */
    @Test
    public void testStartHandlesFileNotFoundException() {
        // Prepare a mock Context/StatusManager to capture the error reporting
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        listener.setContext(mockContext);

        // Use a directory path – FileOutputStream will throw FileNotFoundException
        listener.setFilename(tempDir.getAbsolutePath());

        listener.start();

        // The PrintStream must stay null because opening the file failed
        assertNull("PrintStream should be null after a failure to open the file", listener.getPrintStream());

        // Listener must not be marked as started
        assertFalse("Listener must not be started after a FileNotFoundException", listener.isStarted());

        // Verify that an error status was added to the StatusManager
        verify(mockStatusManager, atLeastOnce()).add(Mockito.any(Status.class));
    }

    /**
     * Ensure that getPrintStream() returns null before start() and a valid
     * PrintStream after start().
     */
    @Test
    public void testGetPrintStreamBeforeAndAfterStart() {
        assertNull("Before start, getPrintStream should return null", listener.getPrintStream());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertNotNull("After start, getPrintStream should return a non‑null PrintStream", listener.getPrintStream());

        listener.stop();
    }

    /**
     * Verify that stop() closes the underlying PrintStream and marks the listener
     * as stopped.  The PrintStream itself cannot be inspected directly for a
     * closed state, but we can assert that the listener reports it is no longer
     * started.
     */
    @Test
    public void testStopClosesPrintStreamAndUpdatesState() {
        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertTrue("Listener must be started before stop", listener.isStarted());

        PrintStream psBefore = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null before stop", psBefore);

        listener.stop();

        assertFalse("Listener must report not started after stop", listener.isStarted());

        // After stop the PrintStream reference is still present (stop() only closes it),
        // but attempts to write should not throw an exception – we just ensure no
        // UnexpectedException is thrown while calling a method on it.
        try {
            psBefore.println("writing after stop – should be ignored");
        } catch (Exception e) {
            fail("Calling methods on the closed PrintStream should not throw an exception");
        }
    }

    /**
     * Verify that setFilename() correctly updates the internal field and that
     * getFilename() returns the same value.
     */
    @Test
    public void testSetAndGetFilename() {
        String customName = "customStatus.log";
        listener.setFilename(customName);
        assertEquals(customName, listener.getFilename());
    }
}
