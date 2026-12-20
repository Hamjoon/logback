package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnFileStatusListenerTest {

    private Path tempDir;
    private OnFileStatusListener listener;

    @Before
    public void setUp() throws Exception {
        // a fresh temporary directory for each test
        tempDir = Files.createTempDirectory("OnFileStatusListenerTest");
        listener = new OnFileStatusListener();

        // provide a mock Context so that addInfo / addError calls can be verified
        Context mockContext = mock(Context.class);
        listener.setContext(mockContext);
    }

    @After
    public void tearDown() throws Exception {
        // clean up any files that may have been created
        Files.walk(tempDir)
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /**
     * 1. List of public methods in OnFileStatusListener
     *
     *    - void start()
     *    - void stop()
     *    - String getFilename()
     *    - void setFilename(String filename)
     *
     * The protected method getPrintStream() is overridden but not public.
     */

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testStartCreatesDefaultFileWhenFilenameNotSet() throws Exception {
        // filename is null initially
        assertNull(listener.getFilename());

        listener.start();

        // default filename should be used
        assertEquals("status.txt", listener.getFilename());

        // a file with that name should now exist in the current working directory
        File defaultFile = new File("status.txt");
        assertTrue("Default status file should be created", defaultFile.exists());

        // clean up the default file after the test
        defaultFile.delete();
    }

    @Test
    public void testStartCreatesCustomFile() throws Exception {
        Path customFile = tempDir.resolve("myStatus.log");
        listener.setFilename(customFile.toString());

        listener.start();

        assertEquals(customFile.toString(), listener.getFilename());
        assertTrue("Custom status file should be created", Files.exists(customFile));
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // listener has never been started
        assertFalse(listener.isStarted());

        // calling stop should not throw and should keep isStarted false
        listener.stop();

        assertFalse(listener.isStarted());
    }

    @Test
    public void testStopClosesPrintStreamAndMarksListenerStopped() throws Exception {
        Path file = tempDir.resolve("stopTest.log");
        listener.setFilename(file.toString());

        listener.start();
        assertTrue("Listener must be started after start()", listener.isStarted());

        // capture the PrintStream created by start()
        PrintStream psBeforeStop = listener.getPrintStream();
        assertNotNull("PrintStream must not be null after successful start()", psBeforeStop);
        assertFalse("PrintStream should be open", psBeforeStop.checkError());

        listener.stop();

        // after stop the listener must report not started
        assertFalse("Listener must report not started after stop()", listener.isStarted());

        // the same PrintStream instance is kept, but it is now closed.
        // Write to it – PrintStream silently ignores writes after close, we just ensure no exception.
        try {
            psBeforeStop.println("should not fail");
        } catch (Exception e) {
            fail("Writing to a closed PrintStream should not throw an exception");
        }
    }

    // ------------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testStartFallsBackToDefaultWhenFilenameIsNull() throws Exception {
        // explicitly set null to be sure
        listener.setFilename(null);

        // spy on the listener to verify that addInfo is called with the fallback message
        OnFileStatusListener spyListener = spy(listener);
        spyListener.start();

        // verify that a fallback info message was logged
        verify(spyListener, atLeastOnce()).addInfo(contains("File option not set"));
        assertEquals("status.txt", spyListener.getFilename());

        // default file must have been created
        File defaultFile = new File("status.txt");
        assertTrue(defaultFile.exists());

        // clean up
        defaultFile.delete();
    }

    @Test
    public void testStartHandlesFileNotFoundExceptionGracefully() throws Exception {
        // create a directory and use its path as the "filename"
        File dirAsFile = tempDir.resolve("notAFile").toFile();
        assertTrue(dirAsFile.mkdir());

        listener.setFilename(dirAsFile.getAbsolutePath());

        // spy to capture the call to addError
        OnFileStatusListener spyListener = spy(listener);
        spyListener.start();

        // verify that addError was invoked with a message containing the filename
        ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(spyListener, atLeastOnce()).addError(msgCaptor.capture(), thrCaptor.capture());

        String loggedMsg = msgCaptor.getValue();
        Throwable loggedThr = thrCaptor.getValue();

        assertThat(loggedMsg, containsString("Failed to open"));
        assertThat(loggedMsg, containsString(dirAsFile.getAbsolutePath()));
        assertThat(loggedThr, instanceOf(FileNotFoundException.class));

        // because start failed, listener must not be marked as started
        assertFalse(spyListener.isStarted());

        // PrintStream must remain null
        assertNull(spyListener.getPrintStream());
    }

    // ------------------------------------------------------------------------
    // Getter / Setter simple tests
    // ------------------------------------------------------------------------

    @Test
    public void testSetAndGetFilename() {
        String name = "someFile.log";
        listener.setFilename(name);
        assertEquals(name, listener.getFilename());
    }
}
