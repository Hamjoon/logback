package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_STest {

    @Test
    public void testStart() throws Exception {
        // Create a temporary file name and delete the file so that the appender
        // will have to create it when start() is invoked.
        File temp = File.createTempFile("logback-test", ".log");
        String path = temp.getAbsolutePath();
        assertTrue("Unable to delete temporary file before test", temp.delete());

        // Set up the appender.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(path);

        // FileAppender (via OutputStreamAppender) requires an encoder.
        // Configure a simple encoder that uses a PatternLayout.
        PatternLayout layout = new PatternLayout();
        layout.setPattern("%msg%n");
        layout.setContext(appender.getContext());
        layout.start();

        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(appender.getContext());
        encoder.setLayout(layout);
        encoder.start();

        appender.setEncoder(encoder);

        // Pre‑condition: the appender must not be started yet.
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // Invoke the method under test.
        appender.start();

        // Post‑conditions.
        assertTrue("Appender should be started after start()", appender.isStarted());
        assertNotNull("OutputStream should be set after start()", appender.getOutputStream());
        assertThat(appender.getOutputStream(),
                Matchers.instanceOf(ResilientFileOutputStream.class));

        // The file must have been created by the appender.
        File created = new File(path);
        assertTrue("Log file should exist after start()", created.exists());

        // Clean up.
        appender.stop();
        assertTrue("Unable to delete log file after test", created.delete());
    }
}
