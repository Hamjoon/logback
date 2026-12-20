package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RollingFileAppender_subAppend_6_SDTest {

    @Test
    public void testSubAppend() throws Exception {
        // ----- set up a temporary directory for log files -----
        Path tempDir = Files.createTempDirectory("rfatest");
        try {
            // ----- basic Logback context -----
            ContextBase context = new ContextBase();

            // ----- configure the RollingFileAppender -----
            RollingFileAppender<Object> appender = new RollingFileAppender<>();
            appender.setContext(context);
            Path logFile = tempDir.resolve("test.log");
            appender.setFile(logFile.toString());
            appender.setAppend(false); // start with a clean file

            // ----- rolling policy (no compression) -----
            FixedWindowRollingPolicy rollingPolicy = new FixedWindowRollingPolicy();
            rollingPolicy.setContext(context);
            rollingPolicy.setParent(appender);
            // pattern without compression suffix
            rollingPolicy.setFileNamePattern(tempDir.resolve("test.%i.log").toString());
            rollingPolicy.setMinIndex(1);
            rollingPolicy.setMaxIndex(3);
            rollingPolicy.start();

            // ----- triggering policy (size based, 10 bytes) -----
            SizeBasedTriggeringPolicy<Object> triggeringPolicy = new SizeBasedTriggeringPolicy<>();
            triggeringPolicy.setContext(context);
            triggeringPolicy.setMaxFileSize(FileSize.valueOf("10B")); // 10 bytes
            triggeringPolicy.start();

            // ----- encoder (simple pattern layout) -----
            PatternLayout layout = new PatternLayout();
            layout.setContext(context);
            layout.setPattern("%msg%n");
            layout.start();

            LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
            encoder.setContext(context);
            encoder.setLayout(layout);
            encoder.start();

            // ----- wire everything together -----
            appender.setRollingPolicy(rollingPolicy);
            appender.setTriggeringPolicy(triggeringPolicy);
            appender.setEncoder(encoder);
            appender.start();

            // ----- invoke the protected subAppend via reflection -----
            Method subAppend = RollingFileAppender.class.getDeclaredMethod("subAppend", Object.class);
            subAppend.setAccessible(true);

            // Message that is 10 characters long; layout adds a newline → 11 bytes total (exceeds 10‑byte limit)
            String longMessage = "1234567890";

            // First call should trigger a rollover before writing the event
            subAppend.invoke(appender, longMessage);

            // ----- verify that a rolled file was created -----
            Path rolledFile = tempDir.resolve("test.1.log");
            assertTrue("Rolled file should exist after first subAppend", Files.exists(rolledFile));

            // The rolled file should be empty because the original file was empty before the first write
            assertEquals("Rolled file should be empty", 0L, Files.size(rolledFile));

            // The active log file should contain the message we just logged
            assertTrue("Active log file should exist", Files.exists(logFile));
            String loggedContent = new String(Files.readAllBytes(logFile));
            assertEquals("Active log file should contain the logged message followed by a newline",
                    longMessage + System.lineSeparator(), loggedContent);

            // ----- clean up the appender -----
            appender.stop();
        } finally {
            // delete temporary files/directories
            try {
                Files.walk(tempDir)
                        .sorted((a, b) -> b.compareTo(a)) // delete children first
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException ignored) {
                            }
                        });
            } catch (IOException ignored) {
            }
        }
    }
}
