package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Test for {@link OnFileStatusListener#getPrintStream()}.
 */
public class OnFileStatusListener_getPrintStream_5_STest {

    /**
     * Subclass that makes the protected {@code getPrintStream()} method public for testing
     * and provides a way to set the target file even if the original {@code setFile}
     * method is not available in the version under test.
     */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {
        public PrintStream getPS() {
            return super.getPrintStream();
        }

        /**
         * Sets the file that the listener will write to. If the original {@code setFile}
         * method exists it will be used; otherwise the private {@code file} field is
         * set via reflection.
         *
         * @param path absolute path of the file
         */
        public void setFile(String path) {
            try {
                // Try to invoke the original setter if it exists
                java.lang.reflect.Method m = OnFileStatusListener.class.getMethod("setFile", String.class);
                m.invoke(this, path);
                return;
            } catch (NoSuchMethodException ignored) {
                // fall‑through to reflection on the field
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // Fallback: directly set the private 'file' field
            try {
                java.lang.reflect.Field fileField = OnFileStatusListener.class.getDeclaredField("file");
                fileField.setAccessible(true);
                fileField.set(this, new File(path));
            } catch (Exception e) {
                throw new RuntimeException("Unable to set file on OnFileStatusListener", e);
            }
        }
    }

    @Test
    public void testGetPrintStream() throws IOException {
        // Create a temporary file that will be used by the listener
        Path tempFilePath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        File tempFile = tempFilePath.toFile();
        tempFile.deleteOnExit();

        // Prepare the listener
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();
        listener.setFile(tempFile.getAbsolutePath());

        // First call – should create a non‑null PrintStream
        PrintStream ps1 = listener.getPS();
        assertNotNull("First call to getPrintStream() must not return null", ps1);

        // Write a line and flush
        String line = "JUnit test line";
        ps1.println(line);
        ps1.flush();

        // Verify that the line was actually written to the file
        List<String> lines = Files.readAllLines(tempFilePath);
        assertTrue("File should contain at least one line", lines.size() > 0);
        assertEquals("The written line should match the expected content", line, lines.get(0));

        // Second call – should return the same PrintStream instance (caching)
        PrintStream ps2 = listener.getPS();
        assertSame("Subsequent calls must return the same PrintStream instance", ps1, ps2);
    }
}
