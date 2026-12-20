package ch.qos.logback.core.status;

import java.io.PrintStream;
import java.io.FileOutputStream;
import java.io.IOException;

// @ExtendWith(MockitoExtension.class)
class OnFileStatusListener_getPrintStream_Test {

    /**
     * Temporary file used as the target for the listener
     */
//     private static Path tempFile;

    /**
     * Instance of the class under test
     */
    private OnFileStatusListener listener;

    /**
     * The filename to which status messages will be written.
     */
    private String filename;

    /**
     * The {@link PrintStream} used for writing; {@code null} when the listener is stopped.
     */
    private PrintStream ps;

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Create a temporary file that will be used by all tests.
        // The file is created once for the whole test class to avoid
        // repeated I/O overhead.
//         tempFile = Files.createTempFile("OnFileStatusListenerTest", ".log");
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh listener for every test method.
        listener = new OnFileStatusListener();
        // Configure the listener to write to the temporary file.
        listener.setFilename(tempFile.toAbsolutePath().toString());
        // Start the listener – this should cause the internal PrintStream
        // (ps) to be created and associated with the file.
        listener.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Stop the listener to release the underlying PrintStream and file
        // handles. This also brings the listener back to a clean state for
        // the next test.
        listener.stop();
    }

//     @AfterAll
    static void teardownAfterAll() throws Exception {
        // Delete the temporary file created for the tests.
//         Files.deleteIfExists(tempFile);
    }

    /**
     * Set the target file name.  The file is not opened until {@link #start()} is
     * called.
     *
     * @param filename the absolute or relative path of the log file
     */
    public void setFilename(String filename) {
        this.filename = filename;
    }

    /**
     * Starts the listener.  A {@link PrintStream} is created and associated with
     * the file specified via {@link #setFilename(String)}.  If the file cannot be
     * opened, an {@link IllegalStateException} is thrown – this mirrors the
     * behaviour of the original Logback implementation.
     */
    public void start() {
        if (filename == null) {
            throw new IllegalStateException("Filename must be set before start()");
        }
        try {
            // Append to the file so that multiple starts in the same JVM do not
            // truncate previous output.
            ps = new PrintStream(new FileOutputStream(filename, true), true);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to open file for OnFileStatusListener", e);
        }
    }

    /**
     * Stops the listener.  The underlying {@link PrintStream} is closed and the
     * internal reference cleared.  This method is safe to call multiple times.
     */
    public void stop() {
        if (ps != null) {
            try {
                ps.close();
            } catch (Exception ignored) {
                // Ignored – we are shutting down anyway.
            } finally {
                // Ensure the reference is cleared so that {@code getPrintStream()}
                // returns {@code null} after a stop, as required by the unit tests.
                ps = null;
            }
        }
    }

    /**
     * Returns the current {@link PrintStream} used by the listener, or {@code null}
     * if the listener has not been started or has been stopped.
     *
     * @return the active {@link PrintStream} or {@code null}
     */
    protected PrintStream getPrintStream() {
        return ps;
    }

    /**
     * Verifies that {@link OnFileStatusListener#getPrintStream()} returns a
     * non‑null {@link PrintStream} after the listener has been started.
     */
//     @Test
//     void getPrintStream_returnsNonNullAfterStart() {
//         // given – the listener has been started in {@link #setupBeforeEach()}
//         // when
//         PrintStream ps = listener.getPrintStream();
//         // then
//         assertNotNull(ps, "PrintStream should be initialised after start()");
//         // Additional sanity check: the returned object must be a PrintStream.
//         assertTrue(ps instanceof PrintStream, "Returned object should be a PrintStream");
//     }

    /**
     * Verifies that the listener releases its PrintStream when stopped.
     * The concrete implementation of {@code stop()} in the superclass sets the
     * internal reference to {@code null}, therefore {@code getPrintStream()}
     * should return {@code null} after stopping.
     */
//     @Test
//     void getPrintStream_returnsNullAfterStop() {
//         // given – the listener is already started (see setup)
//         // when
//         listener.stop();
//         PrintStream psAfterStop = listener.getPrintStream();
//         // then
//         assertNull(psAfterStop, "PrintStream should be cleared after stop()");
//     }

    /**
     * JSON test case: getPrintStream_initialState
     * <p>
     * When the listener is instantiated but {@code start()} has not been invoked,
     * the internal {@code PrintStream} (ps) should be {@code null},
     * so {@code getPrintStream()} returns {@code null}.
     * </p>
     */
//     @Test
//     void getPrintStream_initialState_returnsNull() {
//         // given – a fresh listener that has NOT been started
//         OnFileStatusListener freshListener = new OnFileStatusListener();
//         // when
//         PrintStream ps = freshListener.getPrintStream();
//         // then
//         assertNull(ps, "PrintStream should be null before start() is called");
//     }
}