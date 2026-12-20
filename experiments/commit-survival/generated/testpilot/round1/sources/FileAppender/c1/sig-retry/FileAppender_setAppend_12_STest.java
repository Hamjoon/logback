package ch.qos.logback.core;

import ch.qos.logback.core.encoder.EchoEncoder;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests for {@link FileAppender#setAppend(boolean)}.
 *
 * The original test tried to inspect the private {@code append} field of the
 * underlying {@code ResilientFileOutputStream}.  In recent Logback versions the
 * stream is wrapped in a {@code BufferedOutputStream}, making that field
 * inaccessible.  Instead of relying on internal implementation details we verify
 * the observable behaviour: when {@code setAppend(false)} is used the target
 * file is truncated, and when {@code setAppend(true)} the new data is appended.
 */
public class FileAppender_setAppend_12_STest {

    @Test
    public void testSetAppendFalseTruncatesFile() throws Exception {
        // --------------------------------------------------------------------
        // 1) Prepare a temporary file that already contains some data.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test-false", ".log");
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(),
                "old-content\n".getBytes(StandardCharsets.UTF_8));

        // --------------------------------------------------------------------
        // 2) Configure the appender with append = false and write a new line.
        // --------------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new EchoEncoder<>()); // simple encoder
        appender.setAppend(false);                // <-- the behaviour under test
        appender.start();

        // write a single line (the encoder does not add a line‑separator)
        appender.doAppend("new-content\n");
        appender.stop();

        // --------------------------------------------------------------------
        // 3) Verify that the file now contains ONLY the newly written line.
        // --------------------------------------------------------------------
        String fileContent = Files.readString(tempFile.toPath(), StandardCharsets.UTF_8);
        assertEquals("File should have been truncated when append = false",
                "new-content\n", fileContent);
    }

    @Test
    public void testSetAppendTrueAppendsToFile() throws Exception {
        // --------------------------------------------------------------------
        // 1) Prepare a temporary file that already contains some data.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test-true", ".log");
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(),
                "old-content\n".getBytes(StandardCharsets.UTF_8));

        // --------------------------------------------------------------------
        // 2) Configure the appender with append = true and write a new line.
        // --------------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new EchoEncoder<>());
        appender.setAppend(true);                 // <-- the behaviour under test
        appender.start();

        // write a single line (the encoder does not add a line‑separator)
        appender.doAppend("new-content\n");
        appender.stop();

        // --------------------------------------------------------------------
        // 3) Verify that the file now contains the original content followed by
        //    the newly written line.
        // --------------------------------------------------------------------
        String fileContent = Files.readString(tempFile.toPath(), StandardCharsets.UTF_8);
        assertEquals("File should retain old data and have the new line appended when append = true",
                "old-content\nnew-content\n", fileContent);
    }
}
