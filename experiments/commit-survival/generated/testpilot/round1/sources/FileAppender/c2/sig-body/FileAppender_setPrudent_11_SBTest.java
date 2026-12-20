package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 * The test verifies that the internal {@code prudent} flag influences the type of
 * output stream created when the appender is started.
 */
public class FileAppender_setPrudent_11_SBTest {

    @Test
    public void testSetPrudent() throws IOException {
        // ----- Prepare a temporary file -----
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // ----- Create and configure the appender -----
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false); // deterministic content

        // ----- Case 1: prudent = true -----
        appender.setPrudent(true);
        appender.start();

        // The appender should be started
        assertTrue("Appender should be started when prudent is true", appender.isStarted());

        // The output stream must be a ResilientFileOutputStream when prudent mode is on
        assertThat("Output stream should be ResilientFileOutputStream in prudent mode",
                appender.getOutputStream(), Matchers.instanceOf(ResilientFileOutputStream.class));

        // Clean up before the next case
        appender.stop();

        // ----- Case 2: prudent = false (default) -----
        // Re‑use the same appender instance to avoid extra resource allocation
        appender.setPrudent(false);
        appender.start();

        // The appender should still be started
        assertTrue("Appender should be started when prudent is false", appender.isStarted());

        // In non‑prudent mode the output stream is NOT a ResilientFileOutputStream
        assertThat("Output stream should NOT be ResilientFileOutputStream when prudent is false",
                appender.getOutputStream(), Matchers.not(Matchers.instanceOf(ResilientFileOutputStream.class)));

        // Final clean‑up
        appender.stop();
        // Delete the temporary file (ignore any failure – it's just a test artifact)
        tempFile.delete();
    }
}
