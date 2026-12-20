package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAware;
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

    private Path tempDir;
    private Path tempFile;
    private File defaultStatusFile; // for the default‑filename test

    /**
     * A tiny concrete subclass that simply exposes the protected {@code getPrintStream()}
     * method so that the test code can inspect the stream created by {@link OnFileStatusListener#start()}.
     */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {
        public PrintStream exposePrintStream() {
            return super.getPrintStream();
        }
    }

    @Before
    public void setUp() throws IOException {
        // a dedicated temporary directory for the whole test class
        tempDir = Files.createTempDirectory("OnFileStatusListenerTest");
        // a temporary file that we will use as an explicit filename in some tests
        tempFile = Files.createTempFile(tempDir, "status", ".log");
        // ensure the file is removed before each test (the listener will re‑create it)
        Files.deleteIfExists(tempFile);
        // the default file (status.txt) will be created in the current working directory;
        // we keep a reference to delete it after the test that uses it.
        defaultStatusFile = new File("status.txt");
        if (defaultStatusFile.exists()) {
            defaultStatusFile.delete();
        }
    }

    @After
    public void tearDown() throws IOException {
        // clean up the explicit temporary file
        Files.deleteIfExists(tempFile);
        // clean up the temporary directory
        Files.deleteIfExists(tempDir);
        // clean up the default status file if it was created
        if (defaultStatusFile.exists()) {
            defaultStatusFile.delete();
        }
    }

    /**
     * Verify that when no filename is supplied the listener defaults to
     * {@code "status.txt"}, creates the file, and reports a started state.
     */
    @Test
    public void testDefaultFilenameIsUsedWhenNoneSet() {
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();

        // pre‑condition: filename is null and the default file does not exist
        assertNull("filename should start as null", listener.getFilename());
        assertFalse("default status file must not exist before the test", defaultStatusFile.exists());

        // act
        listener.start();

        // assert
        assertEquals("status.txt", listener.getFilename());
        assertTrue("default status file must have been created", defaultStatusFile.exists());
        assertTrue("listener must be started", listener.isStarted());

        PrintStream ps = listener.exposePrintStream();
        assertNotNull("PrintStream must have been created", ps);

        // cleanup via stop()
        listener.stop();
        assertFalse("listener must be stopped after stop()", listener.isStarted());
    }

    /**
     * Verify that {@code setFilename} / {@code getFilename} work and that the file is
     * created when {@code start()} is called with an explicit filename.
     */
    @Test
    public void testSetAndGetFilenameCreatesFile() throws IOException {
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();

        // Use the temporary file path (the file does not exist yet)
        String explicitPath = tempFile.toAbsolutePath().toString();
        listener.setFilename(explicitPath);
        assertEquals(explicitPath, listener.getFilename());

        // act
        listener.start();

        // assert
        File created = new File(explicitPath);
        assertTrue("The explicit file must have been created by start()", created.exists());
        assertTrue("listener must be started", listener.isStarted());

        PrintStream ps = listener.exposePrintStream();
        assertNotNull("PrintStream must be non‑null after successful start", ps);

        // write a line to ensure the stream is functional
        ps.println("test line");
        ps.flush();

        // cleanup
        listener.stop();
        assertFalse("listener must be stopped", listener.isStarted());

        // verify the content was actually written
        String content = new String(Files.readAllBytes(tempFile));
        assertTrue("File must contain the written line", content.contains("test line"));
    }

    /**
     * Verify that when the underlying {@code FileOutputStream} cannot be opened
     * (e.g., the supplied path points to a directory), the listener does **not**
     * become started and the internal {@code PrintStream} stays {@code null}.
     */
    @Test
    public void testStartFailsWhenFileCannotBeOpened() throws IOException {
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();

        // Point the listener to a directory – opening a FileOutputStream on a directory
        // throws a FileNotFoundException.
        String dirPath = tempDir.toAbsolutePath().toString();
        listener.setFilename(dirPath);

        // act
        listener.start();

        // assert
        assertFalse("listener must not be started after a failure to open the file", listener.isStarted());
        assertNull("PrintStream must be null when start() fails", listener.exposePrintStream());

        // No file should have been created with the directory name
        File shouldNotExist = new File(dirPath);
        assertTrue("The path used is a directory, not a file", shouldNotExist.isDirectory());
    }

    /**
     * Verify that calling {@code stop()} on a listener that has never been started
     * does not throw and leaves the started flag false.
     */
    @Test
    public void testStopWhenNeverStartedIsNoOp() {
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();

        // pre‑condition
        assertFalse("listener must not be started initially", listener.isStarted());

        // act – should be a no‑op and must not throw
        listener.stop();

        // assert
        assertFalse("listener must still be not started after stop()", listener.isStarted());
    }

    /**
     * Verify that after a successful {@code start()}, a subsequent {@code stop()}
     * clears the started flag. The test also checks that the underlying file remains
     * on disk (the listener does not delete it) and that subsequent calls to
     * {@code stop()} are safe.
     */
    @Test
    public void testStopClosesAndLeavesFileIntact() throws IOException {
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();
        String explicitPath = tempFile.toAbsolutePath().toString();
        listener.setFilename(explicitPath);

        listener.start();
        assertTrue("listener must be started after start()", listener.isStarted());

        // write something before stopping
        PrintStream ps = listener.exposePrintStream();
        assertNotNull("PrintStream must be available", ps);
        ps.println("before stop");
        ps.flush();

        // act – stop the listener
        listener.stop();

        // assert
        assertFalse("listener must not be started after stop()", listener.isStarted());

        // The file must still exist and contain the line written before stopping
        assertTrue("The output file must still exist after stop()", new File(explicitPath).exists());
        String content = new String(Files.readAllBytes(tempFile));
        assertTrue("File must contain the line written before stop()", content.contains("before stop"));

        // calling stop again must be safe (no exception)
        listener.stop();
        assertFalse("listener must remain not started after second stop()", listener.isStarted());
    }
}
