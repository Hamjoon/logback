
import org.junit.After;
import org.junit.Before;
import ch.qos.logback.core.status.OnFileStatusListener;
public class OnFileStatusListenerTest {

    private OnFileStatusListener listener;
    private File tempFile;   // used for the “valid path” test
    private File tempDir;    // used for the “directory as filename” test

    @Before
    public void setUp() {
        listener = new OnFileStatusListener();
    }

    @After
    public void tearDown() throws IOException {
        // ensure the listener is stopped so the stream is closed
        if (listener != null) {
            listener.stop();
        }

        // delete files created by the tests
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            // delete possible children first
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }

        // delete the default status.txt that may have been created
        File defaultFile = new File("status.txt");
        if (defaultFile.exists()) {
            defaultFile.delete();
        }
    }

    /* ------------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------------ */

    @Test
    public void testStartWithNullFilenameDefaultsToStatusTxt() {
        // pre‑condition: filename is null
        assertNull(listener.getFilename());

        // invoke start()
        listener.start();

        // default filename must be set
        assertEquals("status.txt", listener.getFilename());

        // listener must be marked as started and a PrintStream must exist
        assertTrue(listener.isStarted());
        assertNotNull(listener.getPrintStream());

        // the default file must have been created on disk
        File f = new File("status.txt");
        assertTrue("default file should exist", f.exists());
    }

    @Test
    public void testSetFilenameAndStartCreatesFile() throws IOException {
        // create a temporary file name (delete the file so the listener creates it)
        tempFile = File.createTempFile("onfilestatus", ".log");
        assertTrue(tempFile.delete());

        listener.setFilename(tempFile.getAbsolutePath());
        listener.start();

        // verify that the filename we set is kept
        assertEquals(tempFile.getAbsolutePath(), listener.getFilename());

        // listener must be started and stream non‑null
        assertTrue(listener.isStarted());
        assertNotNull(listener.getPrintStream());

        // the file must now exist
        assertTrue("file should have been created by start()", tempFile.exists());
    }

    @Test
    public void testStopWhenStartedClosesStreamAndChangesState() {
        listener.setFilename("tempStatus.txt");
        listener.start();

        assertTrue("listener should be started", listener.isStarted());
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream must be non‑null after start", ps);

        // stop the listener
        listener.stop();

        // lifecycle flag must be cleared
        assertFalse("listener should be stopped", listener.isStarted());

        // the underlying stream is closed – writing after close does not throw,
        // but the error flag of the PrintStream becomes true.
        ps.println("write after stop");
        assertTrue("PrintStream should be in error state after being closed", ps.checkError());
    }

    @Test
    public void testStopWithoutStartDoesNothing() {
        assertFalse("listener must not be started initially", listener.isStarted());

        // calling stop() before start() must be safe
        listener.stop();

        // still not started
        assertFalse(listener.isStarted());
    }

    /* ------------------------------------------------------------------
     *  Edge‑case tests
     * ------------------------------------------------------------------ */

    @Test
    public void testStartWithDirectoryAsFilenameResultsInErrorState() throws IOException {
        // create a temporary directory and use its path as the filename
        tempDir = Files.createTempDirectory("onfilestatusDir").toFile();
        assertTrue("tempDir must be a directory", tempDir.isDirectory());

        listener.setFilename(tempDir.getAbsolutePath());
        listener.start();

        // because opening a FileOutputStream on a directory fails,
        // the listener must stay not‑started and the PrintStream must stay null
        assertFalse("listener must not be started after failure", listener.isStarted());
        assertNull("PrintStream must be null after failure", listener.getPrintStream());

        // the filename field must retain the value we supplied
        assertEquals(tempDir.getAbsolutePath(), listener.getFilename());
    }
}
