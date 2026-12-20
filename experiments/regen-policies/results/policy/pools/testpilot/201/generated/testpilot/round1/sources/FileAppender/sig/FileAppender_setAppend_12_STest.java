package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Test for {@link FileAppender#setAppend(boolean)}.
 */
public class FileAppender_setAppend_12_STest {

    @Test
    public void testSetAppend() throws Exception {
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

        PatternLayout layout = new PatternLayout();
        layout.setContext(context);
        layout.setPattern("%msg%n");
        layout.start();

        LayoutWrappingEncoder<ILoggingEvent> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(context);
        encoder.setLayout(layout);
        encoder.start();

        // -----------------------------------------------------------------
        // 1) Verify that setAppend(false) truncates the file on start().
        // -----------------------------------------------------------------
        // Write some data to the file so we can see it being truncated.
        FileUtil.writeFile(tempFile, "pre‑existing data".getBytes(), false);
        assertTrue("File should contain data before truncation", tempFile.length() > 0);

        FileAppender<ILoggingEvent> appenderTruncate = new FileAppender<>();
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
        FileUtil.writeFile(tempFile, initialContent.getBytes(), false);
        long lengthBeforeStart = tempFile.length();
        assertTrue("File must contain the initial content", lengthBeforeStart > 0);

        FileAppender<ILoggingEvent> appenderAppend = new FileAppender<>();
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
