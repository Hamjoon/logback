package ch.qos.logback.core;

import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

/**
 * Test for {@link FileAppender#setAppend(boolean)}.
 */
public class FileAppender_setAppend_12_STest {

    @Test
    public void testSetAppend() throws IOException {
        // -----------------------------------------------------------------
        // Prepare a temporary file that will be used by the appender.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // Build a minimal Logback context and a simple encoder (required
        // for the appender to start).
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%msg%n");
        encoder.start();

        // -----------------------------------------------------------------
        // 1) Verify that setAppend(false) truncates the file on start().
        // -----------------------------------------------------------------
        // Write some data to the file so we can see it being truncated.
        Files.write(tempFile.toPath(),
                "pre-existing data".getBytes(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
        assertTrue("File should contain data before truncation", tempFile.length() > 0);

        FileAppender appenderTruncate = new FileAppender();
        appenderTruncate.setContext(context);
        appenderTruncate.setFile(tempFile.getAbsolutePath());
        appenderTruncate.setEncoder(encoder);
        appenderTruncate.setAppend(false); // <-- the method under test
        appenderTruncate.start();

        assertTrue("Appender should have started", appenderTruncate.isStarted());
        assertEquals("File must be truncated when append is false", 0, tempFile.length());

        appenderTruncate.stop();

        // -----------------------------------------------------------------
        // 2) Verify that setAppend(true) preserves existing file content.
        // -----------------------------------------------------------------
        String initialContent = "initial line\n";
        Files.write(tempFile.toPath(),
                initialContent.getBytes(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
        long lengthBeforeStart = tempFile.length();
        assertTrue("File must contain the initial content", lengthBeforeStart > 0);

        FileAppender appenderAppend = new FileAppender();
        appenderAppend.setContext(context);
        appenderAppend.setFile(tempFile.getAbsolutePath());
        appenderAppend.setEncoder(encoder);
        appenderAppend.setAppend(true); // <-- the method under test
        appenderAppend.start();

        assertTrue("Appender should have started", appenderAppend.isStarted());
        assertEquals("File must retain its content when append is true",
                lengthBeforeStart, tempFile.length());

        // Clean up
        appenderAppend.stop();
    }
}
