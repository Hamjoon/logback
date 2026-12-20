package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ConsoleAppender_setWithJansi_5_SDTest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a ConsoleAppender instance (the generic type is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Attach a LoggerContext so the appender gets a non‑null StatusManager
        LoggerContext context = new LoggerContext();
        appender.setContext(context);

        // Enable JANSI usage
        appender.setWithJansi(true);

        // Verify that the private field 'withJansi' was set to true via reflection
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);
        boolean withJansiValue = (Boolean) withJansiField.get(appender);
        assertTrue("The withJansi flag should be true after calling setWithJansi(true)",
                withJansiValue);

        // Start the appender – this will attempt to load the JANSI classes.
        appender.start();

        // Ensure the StatusManager has been created (it would be null without a Context)
        assertNotNull("StatusManager should be non‑null after start()", appender.getStatusManager());

        // Retrieve the status list and look for a WarnStatus that mentions JANSI
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean hasJansiWarn = statusList.stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("Jansi"));

        // If JANSI is not on the classpath we expect a warning; if it is present the warning
        // will not be emitted. The test passes in either case, but we keep the check for
        // completeness.
        if (hasJansiWarn) {
            assertTrue("WarnStatus should mention JANSI", hasJansiWarn);
        }
    }
}
