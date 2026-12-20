package ch.qos.logback.core.status;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;

/**
 * Tests for {@link OnFileStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default filename handling when none is set.</li>
 *   <li>Setting a custom filename and verifying the file is created.</li>
 *   <li>Behaviour when the file cannot be opened (e.g. a directory).</li>
 *   <li>Stop semantics – the listener must close the stream and clear the started flag.</li>
 *   <li>Simple getter / setter for {@code filename}.</li>
 * </ul>
 *
 * No mocking is used – real {@link java.io.File}, {@link java.io.PrintStream}
 * and the real {@link OnFileStatusListener} implementation are exercised.
 */
public class OnFileStatusListenerTest {

    private OnFileStatusListener listener;
    private File tempFile;
    private File tempDir;

    @Before
    public void setUp() {
        listener = new OnFileStatusListener();
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the listener is stopped and resources are released.
        if (listener != null && listener.isStarted()) {
            listener.stop();
        }

        // Clean up the temporary file (if it was created).
        if (tempFile != null && tempFile.exists()) {
            Files.delete(tempFile.toPath());
        }

        // Clean up the temporary directory.
        if (tempDir != null && tempDir.exists()) {
            Files.delete(tempDir.toPath());
        }

        // Delete the default "status.txt" that may have been created by the default‑filename test.
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /**
     * When {@code filename} is {@code null}, {@link OnFileStatusListener#start()}
     * must default it to {@code "status.txt"} and create a {@link PrintStream}
     * that writes to that file.
     */
    @Test
    public void testDefaultFilenameWhenNull() {
        assertNull("Filename should be null before start()", listener.getFilename());

        listener.start();

        assertEquals("Default filename should be set to status.txt", "status.txt", listener.getFilename());
        assertTrue("Listener must be started", listener.isStarted());

        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after successful start", ps);
        assertFalse("PrintStream should not be closed immediately", ps.checkError());

        // Verify the file actually exists on disk.
        File defaultFile = new File("status.txt");
        assertTrue("File 'status.txt' must have been created", defaultFile.isFile());
    }

    /**
     * Setting a custom filename must cause {@code start()} to open (or create)
     * that file and write to it.
     */
    @Test
    public void testCustomFilenameCreatesFile() throws IOException {
        // Create a temporary file name (the file itself will be created by the listener).
        tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // Delete it now – we only need the path, the listener will create it anew.
        assertTrue("Temp file should be deletable", tempFile.delete());

        String customPath = tempFile.getAbsolutePath();
        listener.setFilename(customPath);
        assertEquals("Getter should return the custom name", customPath, listener.getFilename());

        listener.start();

        assertTrue("Listener must be started", listener.isStarted());
        assertEquals("Filename must remain unchanged after start", customPath, listener.getFilename());

        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after start", ps);

        // Write a test line and flush.
        ps.println("test line");
        ps.flush();

        // Verify that the file now exists and contains the line we wrote.
        assertTrue("Custom file must exist after start", tempFile.isFile());
        String content = new String(Files.readAllBytes(tempFile.toPath()));
        assertTrue("File content should contain the written line", content.contains("test line"));
    }

    /**
     * If the supplied filename points to a directory, opening a {@link FileOutputStream}
     * throws {@link java.io.FileNotFoundException}. The listener must catch the exception,
     * report an error and *not* become started.
     */
    @Test
    public void testStartFailsWhenDirectoryProvided() throws IOException {
        // Create a temporary directory.
        tempDir = Files.createTempDirectory("OnFileStatusListenerDir").toFile();
        assertTrue("Temp directory must exist", tempDir.isDirectory());

        // Point the listener to the directory path.
        listener.setFilename(tempDir.getAbsolutePath());

        listener.start();

        // Because opening the stream fails, the listener must stay not‑started.
        assertFalse("Listener must NOT be started after failure", listener.isStarted());

        // The PrintStream should remain null.
        assertNull("PrintStream must be null when start fails", listener.getPrintStream());
    }

    /**
     * After a successful {@code start()}, calling {@code stop()} must close the underlying
     * {@link PrintStream} and reset the started flag.
     */
    @Test
    public void testStopClosesPrintStreamAndResetsStarted() throws IOException {
        // Use a temporary file to avoid side effects.
        tempFile = File.createTempFile("OnFileStatusListenerStopTest", ".log");
        assertTrue("Temp file should be deletable", tempFile.delete());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        assertTrue("Listener must be started before stop()", listener.isStarted());
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be available before stop()", ps);
        assertFalse("PrintStream should not be closed before stop()", ps.checkError());

        // Perform stop.
        listener.stop();

        assertFalse("Listener must be stopped after stop()", listener.isStarted());

        // After closing, further writes should set the error flag on the PrintStream.
        ps.println("after stop");
        ps.flush();
        assertTrue("PrintStream should be in error state after being closed", ps.checkError());
    }

    /**
     * Simple getter / setter contract for {@code filename}.
     */
    @Test
    public void testSetAndGetFilename() {
        String name = "myStatus.log";
        listener.setFilename(name);
        assertEquals("Getter must return the value set by setter", name, listener.getFilename());
    }
}
