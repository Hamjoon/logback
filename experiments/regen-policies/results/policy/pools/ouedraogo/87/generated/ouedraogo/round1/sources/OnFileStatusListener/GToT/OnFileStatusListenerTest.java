package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class OnFileStatusListenerTest {

    private OnFileStatusListener listener;
    private Path tempFilePath;          // used for tests that need a real file
    private Path defaultFilePath;       // points to the default "status.txt" file (if created)

    @Before
    public void setUp() throws Exception {
        listener = new OnFileStatusListener();
        // give the listener a dummy Context so that the super‑class does not NPE
        listener.setContext(new Context() {
            @Override public void setName(String name) {}
            @Override public String getName() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
        });
        tempFilePath = null;
        defaultFilePath = null;
    }

    @After
    public void tearDown() throws Exception {
        // clean up the temporary file created by the test (if any)
        if (tempFilePath != null) {
            Files.deleteIfExists(tempFilePath);
        }
        // clean up the default file created by the listener (status.txt)
        if (defaultFilePath != null) {
            Files.deleteIfExists(defaultFilePath);
        }
        // also try to delete a possible "status.txt" left in the working directory
        Files.deleteIfExists(new File("status.txt").toPath());
    }

    /** ------------------------------------------------------------
     *  1. getFilename / setFilename basic behaviour
     * ------------------------------------------------------------ */
    @Test
    public void testSetAndGetFilename() {
        String name = "myStatus.log";
        listener.setFilename(name);
        assertEquals(name, listener.getFilename());
    }

    /** ------------------------------------------------------------
     *  2. start() when filename is null → defaults to "status.txt"
     * ------------------------------------------------------------ */
    @Test
    public void testStartWithNullFilenameCreatesDefaultFile() throws Exception {
        // pre‑condition: filename is null
        assertNull(listener.getFilename());

        listener.start();

        // default filename should be set
        assertEquals("status.txt", listener.getFilename());

        // the file should now exist on disk
        defaultFilePath = new File("status.txt").toPath();
        assertTrue(Files.isRegularFile(defaultFilePath));

        // life‑cycle flag must be true
        assertTrue(listener.isStarted());

        // getPrintStream (protected) must return a non‑null PrintStream
        PrintStream ps = (PrintStream) getPrivateField(listener, "ps");
        assertNotNull(ps);
        assertFalse(ps.checkError());
    }

    /** ------------------------------------------------------------
     *  3. start() with a user supplied valid filename
     * ------------------------------------------------------------ */
    @Test
    public void testStartWithCustomFilename() throws Exception {
        // create a temporary file name (the file itself will be created by start())
        tempFilePath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        // delete it so that start() will create a fresh file (append mode works either way)
        Files.deleteIfExists(tempFilePath);
        String customName = tempFilePath.toAbsolutePath().toString();

        listener.setFilename(customName);
        listener.start();

        // filename must be the one we set
        assertEquals(customName, listener.getFilename());

        // the file must now exist
        assertTrue(Files.isRegularFile(tempFilePath));

        // listener must be started
        assertTrue(listener.isStarted());

        // internal PrintStream must be non‑null
        PrintStream ps = (PrintStream) getPrivateField(listener, "ps");
        assertNotNull(ps);
    }

    /** ------------------------------------------------------------
     *  4. start() when the file cannot be opened (FileNotFoundException)
     * ------------------------------------------------------------ */
    @Test
    public void testStartFileNotFoundShouldLeaveListenerUnstarted() throws Exception {
        // Use a directory path – opening a FileOutputStream on a directory throws FileNotFoundException
        String dirPath = System.getProperty("java.io.tmpdir");
        listener.setFilename(dirPath); // a directory, not a file

        listener.start();

        // Listener must not be marked as started
        assertFalse(listener.isStarted());

        // internal PrintStream should stay null
        PrintStream ps = (PrintStream) getPrivateField(listener, "ps");
        assertNull(ps);
    }

    /** ------------------------------------------------------------
     *  5. stop() when listener has not been started – should be a no‑op
     * ------------------------------------------------------------ */
    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // Ensure listener is not started
        assertFalse(listener.isStarted());

        // calling stop should not throw any exception
        listener.stop();

        // still not started
        assertFalse(listener.isStarted());
    }

    /** ------------------------------------------------------------
     *  6. stop() after a successful start – should close the PrintStream
     * ------------------------------------------------------------ */
    @Test
    public void testStopClosesPrintStream() throws Exception {
        // start with a temporary file
        tempFilePath = Files.createTempFile("OnFileStatusListenerTestStop", ".log");
        Files.deleteIfExists(tempFilePath);
        listener.setFilename(tempFilePath.toString());
        listener.start();

        assertTrue(listener.isStarted());

        // capture the PrintStream before stop()
        PrintStream psBefore = (PrintStream) getPrivateField(listener, "ps");
        assertNotNull(psBefore);
        assertFalse(psBefore.checkError());

        // now stop the listener
        listener.stop();

        // after stop the listener must report not started
        assertFalse(listener.isStarted());

        // the internal PrintStream reference should be null (base class clears it)
        PrintStream psAfter = (PrintStream) getPrivateField(listener, "ps");
        assertNull(psAfter);
    }

    /** ------------------------------------------------------------
     *  7. start() called twice – second call must not recreate the file or throw
     * ------------------------------------------------------------ */
    @Test
    public void testStartCalledTwiceIsIdempotent() throws Exception {
        tempFilePath = Files.createTempFile("OnFileStatusListenerTestTwice", ".log");
        Files.deleteIfExists(tempFilePath);
        listener.setFilename(tempFilePath.toString());

        listener.start();
        assertTrue(listener.isStarted());

        // capture the PrintStream instance after first start
        PrintStream firstPs = (PrintStream) getPrivateField(listener, "ps");
        assertNotNull(firstPs);

        // second start – should be a no‑op (the base class guards with isStarted)
        listener.start();

        // still started and the same PrintStream instance should be kept
        assertTrue(listener.isStarted());
        PrintStream secondPs = (PrintStream) getPrivateField(listener, "ps");
        assertSame(firstPs, secondPs);
    }

    // -----------------------------------------------------------------
    // Helper: reflectively read a private field (used for ps verification)
    // -----------------------------------------------------------------
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
