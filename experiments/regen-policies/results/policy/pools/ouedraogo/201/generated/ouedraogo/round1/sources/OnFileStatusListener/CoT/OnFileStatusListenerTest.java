package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnFileStatusListener;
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
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        listener = new OnFileStatusListener();
        // Use a temporary directory as a safe place for test files
        tempDir = Files.createTempDirectory("OnFileStatusListenerTest");
    }

    @After
    public void tearDown() throws IOException {
        // Clean up any files that might have been created
        if (listener.isStarted()) {
            listener.stop();
        }
        Files.walk(tempDir)
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /* -------------------------------------------------
       1. Public method signatures extracted from the class
       -------------------------------------------------
       public void start()
       public void stop()
       public String getFilename()
       public void setFilename(String filename)
       protected PrintStream getPrintStream()
    */

    /* -------------------------------------------------
       2. Basic functionality tests
       ------------------------------------------------- */

    @Test
    public void testDefaultFilenameWhenNotSet() {
        // filename is null initially
        assertNull(listener.getFilename());

        listener.start();

        // After start, default filename should be "status.txt"
        assertEquals("status.txt", listener.getFilename());

        // The listener should be started and have a non‑null PrintStream
        assertTrue(listener.isStarted());
        assertNotNull(listener.getPrintStream());

        // Clean up the file created in the current working directory
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            assertTrue(defaultFile.delete());
        }
    }

    @Test
    public void testSetAndGetFilename() {
        String customName = tempDir.resolve("myStatus.log").toString();
        listener.setFilename(customName);
        assertEquals(customName, listener.getFilename());

        listener.start();

        assertTrue(listener.isStarted());
        assertNotNull(listener.getPrintStream());

        // Verify that the file was actually created
        File created = new File(customName);
        assertTrue("File should have been created by start()", created.exists());
    }

    @Test
    public void testStopClosesPrintStream() throws IOException {
        String fileName = tempDir.resolve("stopTest.txt").toString();
        listener.setFilename(fileName);
        listener.start();

        assertTrue(listener.isStarted());
        PrintStream psBefore = listener.getPrintStream();
        assertNotNull(psBefore);

        listener.stop();

        assertFalse(listener.isStarted());

        // After stop the underlying stream should be closed – writing should cause an IOException
        try {
            psBefore.println("should fail");
            psBefore.flush();
            fail("Expected IOException because the stream has been closed");
        } catch (Exception e) {
            // The exact exception type may vary (IOException or IllegalStateException);
            // we only need to ensure that something went wrong.
            assertTrue(e instanceof IOException || e instanceof IllegalStateException);
        }

        // The file should still exist and contain whatever was written before stop
        File f = new File(fileName);
        assertTrue(f.exists());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // Listener has never been started
        assertFalse(listener.isStarted());

        // Should not throw any exception
        listener.stop();

        // Still not started
        assertFalse(listener.isStarted());
    }

    /* -------------------------------------------------
       3. Edge‑case and exception handling tests
       ------------------------------------------------- */

    @Test
    public void testStartFailsWhenFilenameIsADirectory() throws IOException {
        // Use the temporary directory itself as the "filename"
        String dirPath = tempDir.toAbsolutePath().toString();
        listener.setFilename(dirPath);

        listener.start();

        // Because a directory cannot be opened as a FileOutputStream,
        // start() should catch FileNotFoundException and NOT mark the listener as started.
        assertFalse("Listener should not be started when filename points to a directory", listener.isStarted());

        // PrintStream should remain null
        assertNull(listener.getPrintStream());

        // No file should have been created (the directory already exists)
        File f = new File(dirPath);
        assertTrue("The path should still be a directory", f.isDirectory());
    }

    @Test
    public void testStartDoesNotOverwriteExistingFileAndAppends() throws IOException {
        // Create a file with known content
        File existing = tempDir.resolve("existing.txt").toFile();
        assertTrue(existing.createNewFile());
        Files.write(existing.toPath(), "first line\n".getBytes());

        listener.setFilename(existing.getAbsolutePath());
        listener.start();

        // Write a second line through the listener's PrintStream
        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps);
        ps.println("second line");
        ps.flush();

        listener.stop();

        // Verify that both lines are present (append behavior)
        String content = new String(Files.readAllBytes(existing.toPath()));
        assertTrue(content.contains("first line"));
        assertTrue(content.contains("second line"));
    }

    @Test
    public void testMultipleStartStopCycles() throws IOException {
        String fileName = tempDir.resolve("cycle.txt").toString();
        listener.setFilename(fileName);

        // First cycle
        listener.start();
        assertTrue(listener.isStarted());
        PrintStream ps1 = listener.getPrintStream();
        assertNotNull(ps1);
        ps1.println("cycle1");
        ps1.flush();
        listener.stop();
        assertFalse(listener.isStarted());

        // Second cycle – should reopen the same file and continue appending
        listener.start();
        assertTrue(listener.isStarted());
        PrintStream ps2 = listener.getPrintStream();
        assertNotNull(ps2);
        ps2.println("cycle2");
        ps2.flush();
        listener.stop();

        // Verify file contains both entries
        String content = new String(Files.readAllBytes(new File(fileName).toPath()));
        assertTrue(content.contains("cycle1"));
        assertTrue(content.contains("cycle2"));
    }

    /* -------------------------------------------------
       4. Verification of overridden protected method
       ------------------------------------------------- */

    @Test
    public void testGetPrintStreamReturnsUnderlyingStream() {
        // Before start, getPrintStream should be null
        assertNull(listener.getPrintStream());

        listener.setFilename(tempDir.resolve("ps.txt").toString());
        listener.start();

        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps);
        // The returned stream should be the same instance used by the listener internally
        assertSame(ps, listener.getPrintStream());
    }
}
