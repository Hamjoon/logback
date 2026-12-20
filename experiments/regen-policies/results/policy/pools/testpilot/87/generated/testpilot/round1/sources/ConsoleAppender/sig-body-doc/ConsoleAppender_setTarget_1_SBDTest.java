package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ConsoleTarget;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConsoleAppender_setTarget_1_SBDTest {

    @Test
    public void testSetTarget() throws Exception {
        // Create appender and attach a simple context to capture statuses
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Access the protected 'target' field via reflection
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);

        // 1. Verify that a valid value "System.err" is accepted
        appender.setTarget("System.err");
        Object afterErr = targetField.get(appender);
        assertEquals(ConsoleTarget.SystemErr, afterErr);

        // 2. Verify that a valid value "System.out" is accepted
        appender.setTarget("System.out");
        Object afterOut = targetField.get(appender);
        assertEquals(ConsoleTarget.SystemOut, afterOut);

        // 3. Verify that an invalid value is ignored and a WarnStatus is generated
        appender.setTarget("invalidTargetValue");
        Object afterInvalid = targetField.get(appender);
        // The target should remain the last valid one (System.out)
        assertEquals(ConsoleTarget.SystemOut, afterInvalid);

        // Check that a WarnStatus containing the invalid value was added to the status manager
        StatusManager sm = context.getStatusManager();
        boolean warnFound = false;
        for (Status s : sm.getCopyOfStatusList()) {
            if (s instanceof WarnStatus && s.getMessage().contains("invalidTargetValue")) {
                warnFound = true;
                break;
            }
        }
        assertTrue("A WarnStatus should be recorded for an unrecognised target value", warnFound);
    }
}
