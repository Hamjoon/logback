package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_getPrintStream_Test {

    /**
     * Temporary file used as the target for the listener
     */
    private static Path tempFile;

    /**
     * Instance of the class under test
     */
    private OnFileStatusListener listener;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Create a temporary file that will be used by all tests.
        // The file is created once for the whole test class to avoid
        // repeated I/O overhead.
        tempFile = Files.createTempFile("OnFileStatusListenerTest", ".log");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh listener for every test method.
        listener = new OnFileStatusListener();
        // Configure the listener to write to the temporary file.
        listener.setFilename(tempFile.toAbsolutePath().toString());
        // Start the listener – this should cause the internal PrintStream
        // (ps) to be created and associated with the file.
        listener.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the listener to release the underlying PrintStream and file
        // handles. This also brings the listener back to a clean state for
        // the next test.
        listener.stop();
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Delete the temporary file created for the tests.
        Files.deleteIfExists(tempFile);
    }

    /**
     * Verifies that {@link OnFileStatusListener#getPrintStream()} returns a
     * non‑null {@link PrintStream} after the listener has been started.
     */
    @Test
    void getPrintStream_returnsNonNullAfterStart() {
        // given – the listener has been started in {@link #setupBeforeEach()}
        // when
        PrintStream ps = listener.getPrintStream();
        // then
        assertNotNull(ps, "PrintStream should be initialised after start()");
        // Additional sanity check: the returned object must be a PrintStream.
        assertTrue(ps instanceof PrintStream, "Returned object should be a PrintStream");
    }

    /**
     * Verifies that the listener releases its PrintStream when stopped.
     * The concrete implementation of {@code stop()} in the superclass sets the
     * internal reference to {@code null}, therefore {@code getPrintStream()}
     * should return {@code null} after stopping.
     */
    @Test
    void getPrintStream_returnsNullAfterStop() {
        // given – the listener is already started (see setup)
        // when
        listener.stop();
        PrintStream psAfterStop = listener.getPrintStream();
        // then
        assertNull(psAfterStop, "PrintStream should be cleared after stop()");
    }

    /**
     * JSON test case: getPrintStream_initialState
     * <p>
     * When the listener is instantiated but {@code start()} has not been invoked,
     * the internal {@code PrintStream} (ps) should be {@code null},
     * so {@code getPrintStream()} returns {@code null}.
     * </p>
     */
    @Test
    void getPrintStream_initialState_returnsNull() {
        // given – a fresh listener that has NOT been started
        OnFileStatusListener freshListener = new OnFileStatusListener();
        // when
        PrintStream ps = freshListener.getPrintStream();
        // then
        assertNull(ps, "PrintStream should be null before start() is called");
    }
}
