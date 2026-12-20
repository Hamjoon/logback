package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ConsoleTarget;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConsoleAppender_setTarget_1_SDTest {

    @Test
    public void testSetTarget() throws Exception {
        // Create appender and attach a real context so that statuses are recorded
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Access the private 'target' field via reflection
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);

        // 1. Verify the default target is SystemOut
        Object defaultTarget = targetField.get(appender);
        assertEquals("Default target should be SystemOut", ConsoleTarget.SystemOut, defaultTarget);

        // 2. Set a valid target ("System.err") and verify the change
        appender.setTarget("System.err");
        Object errTarget = targetField.get(appender);
        assertEquals("Target should be changed to SystemErr", ConsoleTarget.SystemErr, errTarget);

        // 3. Set an invalid target and verify that the target remains unchanged
        appender.setTarget("invalid-value");
        Object afterInvalid = targetField.get(appender);
        assertEquals("Invalid value must not change the target", ConsoleTarget.SystemErr, afterInvalid);

        // 4. Verify that a WarnStatus was added to the context's StatusManager
        StatusManager statusManager = context.getStatusManager();
        boolean warnFound = false;
        for (Status status : statusManager.getCopyOfStatusList()) {
            if (status instanceof WarnStatus && status.getMessage().contains("Unexpected target")) {
                warnFound = true;
                break;
            }
        }
        assertTrue("A WarnStatus should be recorded for an unexpected target value", warnFound);
    }
}
