package ch.qos.logback.core.rolling;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RollingFileAppender_subAppend_6_STest {

    /**
     * Verifies that {@code RollingFileAppender#subAppend(E)} writes the formatted
     * event to the underlying file when the appender is correctly configured.
     * The test creates a temporary file, configures a {@code RollingFileAppender}
     * with a simple {@code PatternLayoutEncoder}, invokes the protected
     * {@code subAppend} via a public wrapper, and finally checks that the file
     * contains the expected log message.
     */
    @Test
    public void testSubAppend() throws IOException {
        // ----- 1. Prepare a temporary file for logging -----
        File tempFile = File.createTempFile("rfappender-test", ".log");
        tempFile.deleteOnExit();

        // ----- 2. Create a concrete subclass exposing subAppend -----
        class TestRollingFileAppender extends RollingFileAppender<LoggingEvent> {
            void publicSubAppend(LoggingEvent e) {
                super.subAppend(e);
            }
        }

        TestRollingFileAppender appender = new TestRollingFileAppender();

        // ----- 3. Configure the appender (context, file, encoder) -----
        appender.setContext(ContextUtil.getContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false); // start with a clean file

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(appender.getContext());
        encoder.setPattern("%msg" + CoreConstants.LINE_SEPARATOR);
        encoder.start();

        appender.setEncoder(encoder);
        appender.start();

        // ----- 4. Build a simple LoggingEvent -----
        Logger logger = (Logger) LoggerFactory.getLogger(RollingFileAppender_subAppend_6_STest.class);
        LoggingEvent event = new LoggingEvent(
                Logger.FQCN,
                logger,
                Level.INFO,
                "Hello‑RollingFileAppender",
                null,
                null
        );

        // ----- 5. Invoke the protected subAppend via the public wrapper -----
        appender.publicSubAppend(event);

        // ----- 6. Stop the appender to flush buffers -----
        appender.stop();

        // ----- 7. Verify that the file contains the expected message -----
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()));
        assertTrue("Log file should contain the logged message",
                fileContent.contains("Hello‑RollingFileAppender"));
    }
}
