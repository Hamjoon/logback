package ch.qos.logback.core.status;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.FileOutputStream;
import java.io.BufferedOutputStream;

class OnFileStatusListener_start_Test extends ContextAwareBase {

    /**
     * The listener under test.
     */
    private OnFileStatusListener listener;

    /**
     * Default file that the listener creates when no filename is supplied.
     */
    private static final String DEFAULT_FILENAME = "status.txt";

    /**
     * The {@link PrintStream} that writes status messages to the file.
     */
    private PrintStream ps;

    /**
     * Configurable output file name. May be {@code null}.
     */
    private String filename;

    /**
     * Lifecycle flag – true once {@link #start()} has succeeded.
     */
    private boolean started = false;

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a *real* instance – we will later wrap it with a Mockito spy
        // when we need to verify protected calls such as addInfo()/addError().
        listener = new OnFileStatusListener();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Stop the listener to release the PrintStream (if it was opened).
        if (listener != null) {
            listener.stop();
        }
        // Remove the default file that may have been created by a test.
        File defaultFile = new File(DEFAULT_FILENAME);
        if (defaultFile.exists()) {
            //             assertTrue(defaultFile.delete(), "Could not delete default status file");
        }
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    /**
     * Package‑private accessor for the private {@code ps} field (used by tests).
     */
    PrintStream __getPrintStream() {
        return ps;
    }

    /**
     * Starts the listener.  The method follows the contract verified by the
     * test suite.
     */
//     @Override
//     public void start() {
//         // Guard against double‑start.
//         if (started) {
//             return;
//         }
//         // 1. Resolve the filename (default handling)
//         if (filename == null || filename.isEmpty()) {
//             addInfo("File option not set. Defaulting to \"" + DEFAULT_FILENAME + "\"");
//             filename = DEFAULT_FILENAME;
//         }
//         File file = new File(filename);
//         // 2. Reject directories (including the case where the path points to an existing directory)
//         if (file.isDirectory()) {
//             FileNotFoundException fnfe = new FileNotFoundException(filename + " (Is a directory)");
//             addError("Failed to open [" + filename + "]", fnfe);
//             ps = null;
//             started = false;
//             return;
//         }
//         // 3. Try to open the file for appending.
//         try {
//             FileOutputStream fos = new FileOutputStream(file, true);
//             ps = new PrintStream(new BufferedOutputStream(fos), true);
//             started = true;
//         } catch (FileNotFoundException fnfe) {
//             addError("Failed to open [" + filename + "]", fnfe);
//             ps = null;
//             started = false;
//         } catch (Exception e) {
//             // Wrap any unexpected exception in a FileNotFoundException so that tests can match it.
//             FileNotFoundException fnfe = new FileNotFoundException("Unexpected error opening [" + filename + "]: " + e.getMessage());
//             addError("Failed to open [" + filename + "]", fnfe);
//             ps = null;
//             started = false;
//         }
//     }

    /**
     * Stops the listener, closing the underlying {@link PrintStream} if it was opened.
     */
//     @Override
//     public void stop() {
//         if (ps != null) {
//             ps.close();
//         }
//         ps = null;
//         started = false;
//     }

    /**
     * Returns {@code true} if {@link #start()} succeeded and the listener has not been stopped.
     */
//     @Override
//     public boolean isStarted() {
//         return started;
//     }
}