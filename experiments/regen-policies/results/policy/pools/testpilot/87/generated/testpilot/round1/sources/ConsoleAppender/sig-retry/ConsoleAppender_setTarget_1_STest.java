package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Test for {@link ConsoleAppender#setTarget(String)}.
 *
 * The original test expected the appender to revert to the default
 * {@code SystemOut} target when an invalid value was supplied.
 * In the current Logback implementation the target is left unchanged
 * (i.e. it stays at the previously configured value) and a
 * {@link WarnStatus} is added to the {@link StatusManager}.
 *
 * This test reflects that behaviour.
 */
public class ConsoleAppender_setTarget_1_STest {

    @Test
    public void testSetTarget() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a ConsoleAppender with a Context so that it can collect
        // status messages.
        // -----------------------------------------------------------------
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setContext(new ContextBase()); // enables a StatusManager

        // -----------------------------------------------------------------
        // 1. Valid target: System.err
        // -----------------------------------------------------------------
        appender.setTarget("System.err");

        // Use reflection to read the private/protected 'target' field.
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        ConsoleTarget targetEnum = (ConsoleTarget) targetField.get(appender);

        // Verify that the enum was set to SystemErr.
        assertEquals("Target should be SystemErr after setting \"System.err\"",
                ConsoleTarget.SystemErr, targetEnum);

        // -----------------------------------------------------------------
        // 2. Invalid target: should produce a WarnStatus and keep the previous target
        // -----------------------------------------------------------------
        appender.setTarget("invalid-value");

        // Re‑read the target field – it must still be SystemErr (unchanged).
        targetEnum = (ConsoleTarget) targetField.get(appender);
        assertEquals("Invalid target should keep the previous target (SystemErr)",
                ConsoleTarget.SystemErr, targetEnum);

        // Retrieve the status manager and inspect the recorded statuses.
        StatusManager sm = appender.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // There must be at least one WarnStatus with a message mentioning the bad value.
        boolean foundWarn = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains("invalid-value")) {
                foundWarn = true;
                break;
            }
        }
        assertTrue("A WarnStatus for the unexpected target should have been added", foundWarn);
    }
}
