package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setWithJansi(boolean)}.
 */
public class ConsoleAppender_setWithJansi_5_STest {

    @Test
    public void testSetWithJansi() {
        // Arrange: create a fresh ConsoleAppender instance.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Act: enable Jansi support.
        appender.setWithJansi(true);

        // Assert: the internal flag must reflect the call.
        assertTrue("withJansi flag should be true after setWithJansi(true)", appender.isWithJansi());

        // Determine at runtime whether Jansi is actually on the classpath.
        boolean jansiPresent = Loader.isOnClasspath("org.fusesource.jansi.Ansi");

        // Retrieve the status list that the appender may have populated.
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();

        // If Jansi is NOT present, the appender is expected to emit a WarnStatus.
        if (!jansiPresent) {
            boolean foundWarn = statusList.stream()
                    .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("Jansi"));
            assertTrue("When Jansi is absent, a WarnStatus about Jansi should be added", foundWarn);
        } else {
            // When Jansi is present, there should be no WarnStatus concerning Jansi.
            boolean foundWarn = statusList.stream()
                    .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("Jansi"));
            assertFalse("When Jansi is present, no WarnStatus about Jansi should be added", foundWarn);
        }

        // Act again: disable Jansi support.
        appender.setWithJansi(false);

        // Assert: the flag must now be false.
        assertFalse("withJansi flag should be false after setWithJansi(false)", appender.isWithJansi());
    }
}
