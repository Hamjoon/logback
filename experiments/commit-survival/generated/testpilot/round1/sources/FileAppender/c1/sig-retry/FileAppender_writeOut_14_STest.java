package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link FileAppender#writeOut(Object)}.
 */
public class FileAppender_writeOut_14_STest {

    /**
     * A concrete subclass that makes the protected {@code writeOut} method public
     * so it can be invoked from the test.
     */
    private static class TestFileAppender extends FileAppender<String> {
        public void publicWriteOut(String event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Create a temporary file that will be written by the appender
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();

        // Set up the appender
        TestFileAppender appender = new TestFileAppender();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false); // start with a clean file

        // Simple encoder that just returns the UTF‑8 bytes of the string
        Encoder<String> encoder = new Encoder<String>() {
            private OutputStream os;

            @Override
            public void init(OutputStream os) {
                this.os = os;
            }

            @Override
            public byte[] encode(String event) {
                return event.getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public void close() throws IOException {
                // no resources to close
            }

            @Override
            public byte[] headerBytes() {
                // No header needed for this test
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for this test
                return new byte[0];
            }
        };
        appender.setEncoder(encoder);

        // Start the appender (this opens the underlying ResilientFileOutputStream)
        appender.start();

        // The string we expect to be written to the file
        String expected = "Hello Logback!";

        // Invoke the method under test
        appender.publicWriteOut(expected);

        // Stop the appender to flush and close the file
        appender.stop();

        // Verify the file content
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        String actual = new String(fileBytes, StandardCharsets.UTF_8);
        assertEquals("The content written by writeOut should match the event string", expected, actual);
    }
}
