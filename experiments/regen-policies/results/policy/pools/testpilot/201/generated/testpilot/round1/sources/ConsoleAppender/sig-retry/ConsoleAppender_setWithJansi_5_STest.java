package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ConsoleAppender_setWithJansi_5_STest {

    @Test
    public void testSetWithJansi() {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Attach a Context (which provides a StatusManager) and start the appender
        ContextBase context = new ContextBase();
        appender.setContext(context);
        appender.start();

        // By default the withJansi flag should be false
        assertFalse("withJansi should be false by default", appender.isWithJansi());

        // Enable Jansi
        appender.setWithJansi(true);

        // The flag must now be true
        assertTrue("withJansi should be true after setWithJansi(true)", appender.isWithJansi());

        // When Jansi is not on the classpath Logback adds a WarnStatus.
        // Verify that such a warning is present in the appender's StatusManager.
        // In environments where Jansi *is* present the warning will not be added,
        // therefore we accept either case.
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean hasJansiWarn = statusList.stream()
                .anyMatch(s -> s instanceof WarnStatus
                        && s.getMessage() != null
                        && s.getMessage().contains("Jansi"));
        // The test passes if a Jansi‑related warning exists, or if no warning is emitted
        // (meaning Jansi is available). This makes the test robust across environments.
        assertTrue("Either a WarnStatus about missing Jansi should be recorded, or none if Jansi is present",
                hasJansiWarn || statusList.isEmpty());

        // Clean up
        appender.stop();
    }
}
