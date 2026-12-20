package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code writeOut(E)} method of {@link FileAppender}.
 */
public class FileAppender_writeOut_14_STest {

    /**
     * Simple {@link Encoder} implementation that writes the {@code toString()} of the
     * event directly to the output stream.
     */
    private static class SimpleStringEncoder implements Encoder<String> {
        private OutputStream outputStream;

        @Override
        public void init(OutputStream os) {
            this.outputStream = os;
        }

        @Override
        public void close() throws IOException {
            // No additional resources to close; the appender will close the stream.
        }

        /**
         * Encode the event as UTF‑8 bytes.
         */
        @Override
        public byte[] encode(String event) {
            return event.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    /**
     * Subclass of {@link FileAppender} that makes {@code writeOut(E)} public for testing.
     */
    private static class TestableFileAppender<E> extends FileAppender<E> {
        @Override
        public void writeOut(E event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Create a temporary file that will be written by the appender.
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();

        // Set up the appender with the temporary file and a simple encoder.
        TestableFileAppender<String> appender = new TestableFileAppender<>();
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);
        appender.setEncoder(new SimpleStringEncoder());
        appender.start(); // opens the file output stream

        // Write a known string using the protected writeOut method.
        String message = "HelloFileAppender";
        appender.writeOut(message);
        appender.stop(); // closes the output stream

        // Verify that the file contains exactly the written string.
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("File content should match the encoded event", message, fileContent);
    }
}
