package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConsoleAppender#setWithJansi(boolean)}.
 */
public class ConsoleAppender_setWithJansi_5_SDTest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Arrange: create a fresh ConsoleAppender instance.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setName("testAppender");
        // Explicitly set the target to avoid any default‑initialisation side‑effects.
        // setTarget expects a String, so we use the name supplied by the enum.
        appender.setTarget(ConsoleTarget.SystemOut.getName());

        // Act: enable JANSI usage.
        appender.setWithJansi(true);
        // Start the appender so that any validation logic runs.
        appender.start();

        // -----------------------------------------------------------------
        // 1. Verify that the private 'withJansi' flag is now true.
        // -----------------------------------------------------------------
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);
        boolean withJansiValue = (Boolean) withJansiField.get(appender);
        assertTrue("The withJansi flag should be true after setWithJansi(true)", withJansiValue);

        // -----------------------------------------------------------------
        // 2. Verify that, when JANSI is not on the classpath, a WarnStatus is
        //    added to the appender's StatusManager.
        // -----------------------------------------------------------------
        boolean jansiPresent;
        try {
            Class.forName("org.fusesource.jansi.AnsiConsole");
            jansiPresent = true;
        } catch (ClassNotFoundException e) {
            jansiPresent = false;
        }

        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();

        if (!jansiPresent) {
            // Expect at least one WarnStatus mentioning JANSI.
            boolean foundWarn = statusList.stream()
                    .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("JANSI"));
            assertTrue("When JANSI is absent a WarnStatus about JANSI should be recorded", foundWarn);
        } else {
            // If JANSI *is* present, there should be no WarnStatus about it.
            boolean foundWarn = statusList.stream()
                    .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("JANSI"));
            assertFalse("When JANSI is present no WarnStatus about JANSI should be recorded", foundWarn);
        }

        // Clean up.
        appender.stop();
    }
}
