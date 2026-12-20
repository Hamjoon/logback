package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OnFileStatusListenerTest {

    /**  
     * A tiny concrete subclass that records the last informational and error
     * messages that {@link ContextAwareBase} would normally forward to the
     * {@link ch.qos.logback.core.spi.StatusManager}.  
     * This allows us to assert on the messages without needing a real
     * {@link Context} implementation.  
     */
    private static class RecordingOnFileStatusListener extends OnFileStatusListener {
        String lastInfo;
        String lastError;
        Throwable lastErrorCause;

        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            this.lastInfo = msg;
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastError = msg;
            this.lastErrorCause = ex;
        }
    }

    private RecordingOnFileStatusListener listener;
    private File tempFile;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        listener = new RecordingOnFileStatusListener();
        // a temporary regular file – will be used for the “happy path” tests
        tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // a temporary directory – will be used to provoke a FileNotFoundException
        tempDir = Files.createTempDirectory("OnFileStatusListenerTestDir").toFile();
    }

    @After
    public void tearDown() {
        // clean up any files that may have been created by the listener
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            // the listener may have created a file inside the directory; delete it first
            for (File child : tempDir.listFiles()) {
                child.delete();
            }
            tempDir.delete();
        }
        // the default file “status.txt” may have been created – delete it if present
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /**
     * Verify that {@code setFilename}/{@code getFilename} work as simple bean
     * methods.
     */
    @Test
    public void testSetAndGetFilename() {
        listener.setFilename("myCustomFile.txt");
        assertEquals("myCustomFile.txt", listener.getFilename());
    }

    /**
     * When {@code filename} is {@code null} the listener should default to
     * “status.txt”, create the file and report the defaulting via an info
     * message.
     */
    @Test
    public void testStartWithNullFilenameDefaultsToStatusTxt() {
        // pre‑condition: filename is null
        assertNull(listener.getFilename());

        listener.start();

        // the listener should have set the default name
        assertEquals("status.txt", listener.getFilename());

        // the default info message must have been recorded
        assertThat(listener.lastInfo, containsString("File option not set"));
        assertThat(listener.lastInfo, containsString("status.txt"));

        // a file with that name should now exist in the current working directory
        File defaultFile = new File("status.txt");
        assertTrue("Default file should have been created", defaultFile.isFile());

        // the listener must be marked as started
        assertTrue(listener.isStarted());

        // the print stream must be non‑null and usable
        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps);
        ps.println("test line");
        ps.flush();
    }

    /**
     * When a valid, writable filename is supplied the listener must open the
     * file in append mode and become started.
     */
    @Test
    public void testStartWithValidFilenameOpensFile() {
        listener.setFilename(tempFile.getAbsolutePath());

        listener.start();

        // filename should stay unchanged
        assertEquals(tempFile.getAbsolutePath(), listener.getFilename());

        // no info or error messages should have been emitted
        assertNull(listener.lastInfo);
        assertNull(listener.lastError);

        // the listener must be started and the stream must point to the file
        assertTrue(listener.isStarted());
        assertNotNull(listener.getPrintStream());

        // write something and verify the file contains it
        listener.getPrintStream().println("hello world");
        listener.getPrintStream().flush();

        // read back the file content
        try {
            String content = new String(Files.readAllBytes(tempFile.toPath()));
            assertThat(content, containsString("hello world"));
        } catch (IOException e) {
            fail("Unable to read back the temporary file: " + e.getMessage());
        }
    }

    /**
     * Supplying a directory name as the target file should cause a
     * {@link java.io.FileNotFoundException}. The listener must report the
     * error via {@code addError} and must **not** become started.
     */
    @Test
    public void testStartWithDirectoryPathFailsGracefully() {
        // point the listener at a directory (which cannot be opened as a file)
        listener.setFilename(tempDir.getAbsolutePath());

        listener.start();

        // an error message must have been recorded
        assertNotNull("Expected an error message", listener.lastError);
        assertThat(listener.lastError, containsString(tempDir.getAbsolutePath()));
        assertNotNull("Error cause should be present", listener.lastErrorCause);
        assertTrue(listener.lastErrorCause instanceof java.io.FileNotFoundException);

        // the listener must **not** be started
        assertFalse(listener.isStarted());

        // the print stream must remain null
        assertNull(listener.getPrintStream());
    }

    /**
     * Calling {@code stop()} on a listener that has never been started must be
     * a no‑op and must not throw any exception.
     */
    @Test
    public void testStopWhenNeverStartedDoesNothing() {
        // ensure the listener is in the never‑started state
        assertFalse(listener.isStarted());

        // this should simply return
        listener.stop();

        // still not started
        assertFalse(listener.isStarted());
    }

    /**
     * After a successful {@code start()}, {@code stop()} must close the
     * underlying {@link PrintStream}.  A closed {@link PrintStream} throws an
     * {@link IOException} on write; we verify this by attempting to write
     * after the stop and checking that the stream’s error flag is set.
     */
    @Test
    public void testStopClosesPrintStream() {
        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps);
        assertFalse(ps.checkError());

        // stop the listener – this should close the stream
        listener.stop();

        // after close, writing should set the error flag (PrintStream swallows the
        // IOException but records the error)
        ps.println("should fail");
        ps.flush();

        assertTrue("PrintStream should be in error state after being closed", ps.checkError());

        // listener must be marked as stopped
        assertFalse(listener.isStarted());
    }

    /**
     * {@code getPrintStream()} should return {@code null} before {@code start()}
     * and a non‑null stream after a successful start.
     */
    @Test
    public void testGetPrintStreamBeforeAndAfterStart() {
        assertNull("PrintStream should be null before start", listener.getPrintStream());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertNotNull("PrintStream should be non‑null after start", listener.getPrintStream());
    }
}
