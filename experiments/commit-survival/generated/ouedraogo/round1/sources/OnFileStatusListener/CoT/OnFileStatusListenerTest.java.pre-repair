package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Test;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link OnFileStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API: {@code start()}, {@code stop()}, {@code getFilename()}, {@code setFilename(String)}</li>
 *   <li>default filename handling</li>
 *   <li>custom filename handling</li>
 *   <li>error handling when the file cannot be opened (FileNotFoundException)</li>
 *   <li>behaviour of {@code stop()} when the listener has not been started</li>
 *   <li>resource clean‑up (PrintStream close)</li>
 * </ul>
 *
 * A small concrete subclass is used to capture calls to {@code addError(...)} without
 * needing to mock the internal {@code ContextAwareBase} machinery.
 */
public class OnFileStatusListenerTest {

    private static final String DEFAULT_FILENAME = "status.txt";

    /** A tiny concrete subclass that records error messages for verification. */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
            super.addError(msg, ex);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Clean up the default file after each test that may have created it. */
    @After
    public void cleanDefaultFile() {
        File defaultFile = new File(DEFAULT_FILENAME);
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /**
     * Verify that when no filename is supplied, {@code start()} defaults to
     * {@code "status.txt"} and creates the file.
     */
    @Test
    public void testStartCreatesDefaultFile() throws IOException {
        OnFileStatusListener listener = new OnFileStatusListener();

        // pre‑condition: filename is null
        assertNull("filename should be null before start()", listener.getFilename());

        listener.start();

        // default filename must be set
        assertEquals("Default filename must be used", DEFAULT_FILENAME, listener.getFilename());

        // the file must exist on disk
        File f = new File(DEFAULT_FILENAME);
        assertTrue("Default status file should have been created", f.exists());

        // the listener must be marked as started (inherited from LifeCycle)
        assertTrue("Listener should be started after successful start()", listener.isStarted());

        // clean up
        listener.stop();
        f.delete();
    }

    /**
     * Verify that a user supplied filename is honoured and the file is created.
     */
    @Test
    public void testSetFilenameAndStart() throws IOException {
        // create a temporary path that does NOT exist yet (so the listener will create it)
        Path tempPath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        Files.deleteIfExists(tempPath); // we want the listener to create it
        String customFile = tempPath.toAbsolutePath().toString();

        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(customFile);
        assertEquals("Filename must be stored via setFilename()", customFile, listener.getFilename());

        listener.start();

        // after start the file must exist
        File created = new File(customFile);
        assertTrue("Custom status file should have been created", created.exists());

        // listener must be started
        assertTrue(listener.isStarted());

        // clean up
        listener.stop();
        created.delete();
    }

    /**
     * Simulate a failure to open the file (e.g., the supplied path is a directory).
     * The listener must not be marked as started and must record an error.
     */
    @Test
    public void testStartFileNotFoundException() throws IOException {
        // create a temporary directory – trying to open it as a file will cause FileNotFoundException
        Path tempDir = Files.createTempDirectory("OnFileStatusListenerDir");
        String dirPath = tempDir.toAbsolutePath().toString();

        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();
        listener.setFilename(dirPath);
        listener.start();

        // the listener must NOT be started
        assertFalse("Listener must not be started when file cannot be opened", listener.isStarted());

        // an error message containing the problematic filename must have been recorded
        boolean containsPath = listener.getErrorMessages().stream()
                .anyMatch(msg -> msg != null && msg.contains(dirPath));
        assertTrue("Error message should contain the filename that caused the problem", containsPath);
    }

    /**
     * Calling {@code stop()} on a listener that has never been started must be a no‑op
     * and must not throw any exception.
     */
    @Test
    public void testStopWithoutStartDoesNothing() {
        OnFileStatusListener listener = new OnFileStatusListener();
        // should not throw
        listener.stop();

        // after a no‑op stop the listener must still be not started
        assertFalse("Listener must remain not started after stop() without prior start()", listener.isStarted());
    }

    /**
     * Verify that {@code stop()} closes the underlying {@link PrintStream}.
     * The test checks that no exception is thrown and that the stream
     * is no longer usable for further writes (the stream reports an error flag).
     */
    @Test
    public void testStopClosesPrintStream() throws IOException {
        // use a temporary file for the listener
        Path tempFile = Files.createTempFile("OnFileStatusListenerCloseTest", ".log");
        Files.deleteIfExists(tempFile);
        String filename = tempFile.toAbsolutePath().toString();

        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFilename(filename);
        listener.start();

        // obtain the PrintStream created by the listener
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after successful start()", ps);
        assertFalse("PrintStream must be open (no error flag) before stop()", ps.checkError());

        // stop the listener – this should close the stream
        listener.stop();

        // after close, further writes should set the error flag (PrintStream swallows IOException)
        ps.println("writing after close");
        assertTrue("PrintStream should report an error after being closed", ps.checkError());

        // clean up the temporary file
        new File(filename).delete();
    }
}
