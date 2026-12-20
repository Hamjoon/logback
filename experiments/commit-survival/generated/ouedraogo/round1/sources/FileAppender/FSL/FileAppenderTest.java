package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FileAppenderTest {

    /**
     * Simple {@link Encoder} implementation for {@link String} events.
     */
    private static class StringEncoder implements Encoder<String> {
        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }

        @Override
        public void init(OutputStream os) throws IOException {
            // no‑op
        }
    }

    @Test
    public void testSetFileTrimsAndHandlesNull() {
        FileAppender<String> appender = new FileAppender<>();

        // Normal case – leading/trailing spaces are trimmed
        appender.setFile("   mylog.log   ");
        assertEquals("mylog.log", appender.rawFileProperty());

        // Null case – should keep null
        appender.setFile(null);
        assertNull(appender.rawFileProperty());
    }

    @Test
    public void testAppendFlagDefaultAndSetter() {
        FileAppender<String> appender = new FileAppender<>();

        // default is true
        assertTrue(appender.isAppend());

        // change to false
        appender.setAppend(false);
        assertFalse(appender.isAppend());

        // change back to true
        appender.setAppend(true);
        assertTrue(appender.isAppend());
    }

    @Test
    public void testPrudentFlagDefaultAndSetter() {
        FileAppender<String> appender = new FileAppender<>();

        // default is false
        assertFalse(appender.isPrudent());

        appender.setPrudent(true);
        assertTrue(appender.isPrudent());

        appender.setPrudent(false);
        assertFalse(appender.isPrudent());
    }

    @Test
    public void testSetBufferSizeReflectively() throws Exception {
        FileAppender<String> appender = new FileAppender<>();

        FileSize newSize = new FileSize(4096L);
        appender.setBufferSize(newSize);

        // Use reflection to read the private field
        Field field = FileAppender.class.getDeclaredField("bufferSize");
        field.setAccessible(true);
        FileSize stored = (FileSize) field.get(appender);
        assertEquals(4096L, stored.getSize());
    }

    @Test
    public void testOpenFileCreatesFileAndSetsOutputStream() throws IOException {
        File tempFile = File.createTempFile("fa_test_", ".log");
        // Delete the file so that openFile will have to recreate it (and its parent dirs)
        tempFile.delete();

        FileAppender<String> appender = new FileAppender<>();
        appender.setAppend(false);
        appender.setBufferSize(new FileSize(1024L));

        // openFile should create the file and set a ResilientFileOutputStream as the output stream
        appender.openFile(tempFile.getAbsolutePath());

        // Verify that the file now exists
        assertTrue("File should have been created by openFile()", tempFile.exists());

        // Verify that the output stream is of the expected type
        OutputStream os = appender.getOutputStream();
        assertNotNull(os);
        assertTrue(os instanceof ResilientFileOutputStream);
    }

    @Test
    public void testWriteOutInPrudentModeWritesBytesToFile() throws IOException {
        // Create a temporary file that will receive the log output
        File tempFile = File.createTempFile("fa_prudent_", ".log");
        tempFile.deleteOnExit();

        FileAppender<String> appender = new FileAppender<>();
        appender.setPrudent(true);               // enable prudent mode
        appender.setAppend(false);               // start with a fresh file
        appender.setEncoder(new StringEncoder()); // simple encoder that writes raw string bytes

        // Open the file – this also installs the ResilientFileOutputStream
        appender.openFile(tempFile.getAbsolutePath());

        // Write a couple of events
        appender.writeOut("first line");
        appender.writeOut("second line");

        // Close the appender cleanly
        appender.stop();

        // Verify file content – the two strings should be concatenated exactly as written
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        String fileContent = new String(fileBytes, StandardCharsets.UTF_8);
        assertEquals("first linesecond line", fileContent);
    }

    @Test
    public void testStartDoesNotStartWhenFilePropertyIsMissing() {
        FileAppender<String> appender = new FileAppender<>();

        // No file is set – start() should detect the mis‑configuration and NOT start the appender
        appender.start();

        // The appender should not be marked as started
        assertFalse(appender.isStarted());
    }

    @Test
    public void testRawFilePropertyReturnsExactSetValue() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setFile("   spaced.log   ");

        // rawFileProperty returns the trimmed value (setFile does the trimming)
        assertEquals("spaced.log", appender.rawFileProperty());

        // getFile should return the same value
        assertEquals(appender.getFile(), appender.rawFileProperty());
    }
}
