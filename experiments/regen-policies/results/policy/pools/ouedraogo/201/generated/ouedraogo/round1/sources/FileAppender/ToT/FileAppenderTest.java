package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FileAppenderTest {

    private File tempFile;
    private FileAppender<String> appender;

    /**
     * A very small {@link Encoder} implementation that simply converts a {@link String}
     * into its UTF‑8 byte representation.  The additional methods required by the
     * {@code Encoder} contract are implemented as no‑ops because they are not used
     * by the {@code FileAppender} in the tests.
     */
    private static class StringEncoder implements Encoder<String> {

        private OutputStream outputStream;

        @Override
        public byte[] encode(String event) {
            if (event == null) {
                return null;
            }
            return event.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public void close() throws IOException {
            if (outputStream != null) {
                outputStream.close();
            }
        }

        @Override
        public void init(OutputStream os) throws IOException {
            this.outputStream = os;
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @Before
    public void setUp() throws IOException {
        // Create a temporary file that will be used by the appender.
        Path path = Files.createTempFile("fileAppenderTest", ".log");
        tempFile = path.toFile();
        // Ensure the file is deleted on JVM exit – the test also deletes it explicitly.
        tempFile.deleteOnExit();

        appender = new FileAppender<>();
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);               // start with truncation mode
        appender.setEncoder(new StringEncoder()); // simple encoder for String events
    }

    @After
    public void tearDown() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verify that {@code setFile(String)} trims leading/trailing spaces and correctly
     * handles a {@code null} argument.
     */
    @Test
    public void testSetFileTrimsSpacesAndHandlesNull() {
        appender.setFile("   " + tempFile.getAbsolutePath() + "   ");
        assertEquals(tempFile.getAbsolutePath(), appender.getFile());

        appender.setFile(null);
        assertNull(appender.getFile());
    }

    /**
     * Verify the default value of {@code append} is {@code true} and that the
     * {@code setAppend(boolean)} mutator works as expected.
     */
    @Test
    public void testAppendFlagDefaultAndSetter() {
        // The default is true (as defined in the source)
        assertTrue(appender.isAppend());

        // Change the flag and verify
        appender.setAppend(false);
        assertFalse(appender.isAppend());
    }

    /**
     * Basic lifecycle test: after {@code start()} the appender should be started,
     * the underlying {@link ResilientFileOutputStream} must be created, and a
     * log event written via {@code doAppend(...)} must appear in the target file.
     */
    @Test
    public void testStartAndWrite() throws Exception {
        // start the appender – this should open the file
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // write a simple message
        String message = "Hello, Logback!";
        appender.doAppend(message);

        // flush and stop to make sure everything is persisted
        appender.stop();

        // read the file content and verify the message is present
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertTrue("File should contain the logged message", fileContent.contains(message));
    }

    /**
     * When {@code prudent} mode is enabled the appender must force {@code append}
     * to {@code true} (even if the user set it to {@code false}) and must write
     * using the safe, lock‑based path.
     */
    @Test
    public void testPrudentModeEnforcesAppendAndWritesSafely() throws Exception {
        // configure prudent mode and deliberately set append to false
        appender.setPrudent(true);
        appender.setAppend(false);
        appender.start();

        // after start the appender must have corrected the flag
        assertTrue("Prudent mode must enforce append=true", appender.isAppend());

        // write a message
        String message = "Prudent mode test";
        appender.doAppend(message);
        appender.stop();

        // read back the file content
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertTrue("Message must be written in prudent mode", fileContent.contains(message));
    }

    /**
     * Verify that {@code openFile(String)} creates missing parent directories,
     * creates a {@link ResilientFileOutputStream}, and associates it with the appender.
     */
    @Test
    public void testOpenFileCreatesParentDirectoriesAndOutputStream() throws Exception {
        // Create a nested temporary directory structure
        File nestedDir = new File(tempFile.getParentFile(), "nested/dir/structure");
        File nestedFile = new File(nestedDir, "nested.log");

        // Ensure the directory does not exist before the call
        assertFalse("Parent directory must not exist before openFile", nestedDir.exists());

        // Configure the appender to use the nested file
        appender.setFile(nestedFile.getAbsolutePath());
        appender.start();

        // The directory hierarchy should now exist
        assertTrue("Parent directories should be created", nestedDir.isDirectory());

        // The underlying output stream must be a ResilientFileOutputStream
        assertTrue("Output stream should be ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // Clean up the created directories
        appender.stop();
        deleteRecursively(nestedDir);
    }

    /**
     * Utility method to delete a directory tree recursively.
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
