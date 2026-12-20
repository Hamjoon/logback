package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingFileAppender_getFile_4_STest {

    /**
     * A minimal {@link RollingPolicy} implementation that simply returns the file name
     * we provide. This avoids the {@code NullPointerException} that occurs when the
     * {@code RollingFileAppender} tries to delegate to a {@code null} rolling policy.
     */
    private static class StubRollingPolicy extends RollingPolicy {
        private final String fileName;

        StubRollingPolicy(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getActiveFileName() {
            return fileName;
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op
        }
    }

    @Test
    public void testGetFile() {
        // Arrange: create a RollingFileAppender and configure a file name
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        String expectedFile = "target/test-output/rolling-file-appender.log";

        // The appender needs a non‑null rolling policy; we provide a stub that returns
        // the file name we set.
        appender.setRollingPolicy(new StubRollingPolicy(expectedFile));

        // A context is required for the appender lifecycle; use a simple ContextBase.
        appender.setContext(new ContextBase());

        // Set the file name (this also stores it in the underlying FileAppender)
        appender.setFile(expectedFile);

        // Start the appender so that internal state (including the rolling policy) is
        // properly initialised.
        appender.start();

        // Act: retrieve the file name via getFile()
        String actualFile = appender.getFile();

        // Assert: the returned file name matches the one we set
        assertEquals(
                "RollingFileAppender#getFile() should return the file name that was set",
                expectedFile,
                actualFile
        );
    }
}
