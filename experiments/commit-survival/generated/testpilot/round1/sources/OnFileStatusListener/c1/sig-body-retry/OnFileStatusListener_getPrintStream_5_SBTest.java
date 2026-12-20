package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code getPrintStream()} method of {@link OnFileStatusListener}.
 * The test creates a temporary file, configures the listener to write to that file,
 * starts the listener (which opens the underlying {@link PrintStream}), verifies that
 * the returned stream is non‑null, writes a line to it, flushes, stops the listener
 * (which closes the stream) and finally checks that the written line is present in
 * the file.
 */
public class OnFileStatusListener_getPrintStream_5_SBTest {

    @Test
    public void testGetPrintStream() throws IOException {
        // 1. Create a temporary file that will receive the status output.
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // Ensure the file is deleted on JVM exit (in case the test fails before cleanup).
        tempFile.deleteOnExit();

        // 2. Instantiate the listener using the no‑arg constructor.
        OnFileStatusListener listener = new OnFileStatusListener();

        // 3. Configure the listener to write to the temporary file.
        //    The API expects a String path, not a File object.
        listener.setFile(tempFile.getAbsolutePath());

        // 4. Start the listener – this triggers the creation of the underlying PrintStream.
        listener.start();

        // 5. Retrieve the PrintStream via the protected method (accessible because we are
        //    in the same package).
        PrintStream ps = listener.getPrintStream();

        // 6. Verify that the PrintStream is not null.
        assertNotNull("PrintStream should have been created by start()", ps);

        // 7. Write a known line to the stream and flush it.
        String expectedLine = "JUnit test line";
        ps.println(expectedLine);
        ps.flush();

        // 8. Stop the listener to close the stream cleanly.
        listener.stop();

        // 9. Read the file content and assert that it contains the line we wrote.
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertTrue("File should contain the line written via getPrintStream()",
                fileContent.contains(expectedLine));

        // 10. Clean up the temporary file.
        assertTrue("Temporary file should be deletable", tempFile.delete());
    }
}
