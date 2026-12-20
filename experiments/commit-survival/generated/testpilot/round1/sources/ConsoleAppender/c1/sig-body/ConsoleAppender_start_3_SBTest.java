package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;

/**
 * Tests the {@link ConsoleAppender#start()} method.
 */
public class ConsoleAppender_start_3_SBTest {

    /**
     * A thin subclass that captures the {@link OutputStream} passed to
     * {@code setOutputStream}. This allows us to verify that {@code start()}
     * selects the correct stream (and does not wrap it when {@code withJansi}
     * is {@code false}).
     */
    private static class TestConsoleAppender extends ConsoleAppender<Object> {
        OutputStream capturedStream;

        @Override
        protected void setOutputStream(OutputStream os) {
            this.capturedStream = os;
            super.setOutputStream(os);
        }
    }

    @Test
    public void testStart() {
        // Arrange: create the test appender and configure it.
        TestConsoleAppender appender = new TestConsoleAppender();
        // Use the standard System.out target.
        appender.setTarget("System.out");
        // Disable Jansi wrapping so we can compare the raw stream.
        appender.setWithJansi(false);

        // Act: start the appender.
        appender.start();

        // Assert: the appender should be started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Assert: the output stream set by start() must be the System.out stream.
        assertSame("OutputStream should be System.out when withJansi is false",
                System.out, appender.capturedStream);
    }
}
