package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.layout.LayoutBase;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link RollingFileAppender#subAppend(Object)}.
 *
 * <p>The original test relied on Logback‑classic classes (e.g. {@code LoggingEvent},
 * {@code PatternLayoutEncoder}) which are not present in the execution environment.
 * This version uses only Logback‑core APIs:
 *
 * <ul>
 *   <li>the generic type of {@code RollingFileAppender} is {@code String}</li>
 *   <li>a simple {@code LayoutBase<String>} implementation formats the message</li>
 *   <li>a {@code LayoutWrappingEncoder<String>} writes the formatted string to the file</li>
 *   <li>the {@code ContextBase} replaces the missing {@code ContextUtil.getContextBase()}</li>
 * </ul>
 *
 * The test creates a temporary file, configures the appender, writes a single
 * message via a public wrapper around the protected {@code subAppend} method,
 * stops the appender to flush buffers, and finally checks that the file
 * contains the expected text.
 */
public class RollingFileAppender_subAppend_6_STest {

    /**
     * Verifies that {@code RollingFileAppender#subAppend(E)} writes the formatted
     * event to the underlying file when the appender is correctly configured.
     */
    @Test
    public void testSubAppend() throws IOException {
        // 1. Prepare a temporary file for logging
        File tempFile = File.createTempFile("rfappender-test", ".log");
        tempFile.deleteOnExit();

        // 2. Concrete subclass exposing subAppend for a String event
        class TestRollingFileAppender extends RollingFileAppender<String> {
            void publicSubAppend(String e) {
                super.subAppend(e);
            }
        }

        TestRollingFileAppender appender = new TestRollingFileAppender();

        // 3. Configure the appender (context, file, encoder)
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false); // start with a clean file

        // Simple layout that just returns the message unchanged
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Append a platform‑independent line separator like the original pattern
                return event + CoreConstants.LINE_SEPARATOR;
            }
        };
        layout.setContext(appender.getContext());
        layout.start();

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(appender.getContext());
        encoder.setLayout(layout);
        encoder.start();

        appender.setEncoder(encoder);
        appender.start();

        // 4. Invoke the protected subAppend via the public wrapper
        String message = "Hello‑RollingFileAppender";
        appender.publicSubAppend(message);

        // 5. Stop the appender to flush buffers
        appender.stop();

        // 6. Verify that the file contains the expected message
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()));
        assertTrue("Log file should contain the logged message",
                fileContent.contains(message));
    }
}
