package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Test for {@link RollingFileAppender#setFile(String)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code RollingFileAppender} expects a {@link RollingPolicy} to be present.
 * A minimal no‑op {@code RollingPolicy} implementation is provided so that the
 * appender can be exercised without involving the full rolling infrastructure.
 */
public class RollingFileAppender_setFile_3_STest {

    /**
     * A very small {@link RollingPolicy} implementation that does nothing.
     * It only satisfies the contract required by {@link RollingFileAppender}
     * for the purpose of this test.
     */
    private static class DummyRollingPolicy<E> extends RollingPolicyBase<E> {
        @Override
        public void rollover() {
            // No‑op
        }

        @Override
        public String getActiveFileName() {
            // Returning {@code null} is acceptable for this test – the appender
            // never uses the value when we only call {@code setFile()}.
            return null;
        }
    }

    @Test
    public void testSetFile() throws Exception {
        // Create a temporary file name (the file itself does not need to exist for setFile)
        Path tempFile = Files.createTempFile("rollingFileAppenderTest", ".log");
        String firstPath = tempFile.toAbsolutePath().toString();

        // Instantiate the appender and give it a minimal context
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // Install a dummy rolling policy so that setFile() does not hit a NPE
        appender.setRollingPolicy(new DummyRollingPolicy<>());
        // The triggering policy is not needed for this test, but the appender
        // expects it to be non‑null when started. Providing a simple one avoids
        // any side effects.
        appender.setTriggeringPolicy(new SizeBasedTriggeringPolicy<>());

        // First call to setFile
        appender.setFile(firstPath);
        assertEquals("The file name should be stored after the first setFile call",
                firstPath, appender.getFile());

        // Change the file name and verify that the internal state is updated
        String secondPath = firstPath + ".new";
        appender.setFile(secondPath);
        assertEquals("The file name should be updated after a second setFile call",
                secondPath, appender.getFile());

        // Clean up the temporary file created for the test
        Files.deleteIfExists(tempFile);
    }
}
