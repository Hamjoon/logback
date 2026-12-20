package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConsoleAppender_setTarget_1_SDTest {

    @Test
    public void testSetTarget() throws Exception {
        // 1. create appender and attach a real context so that statuses are recorded
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // 2. access the private 'target' field via reflection
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);

        // 3. verify the default target is SystemOut
        Object defaultTarget = targetField.get(appender);
        assertEquals("Default target should be SystemOut",
                ConsoleAppender.Target.SystemOut, defaultTarget);

        // 4. set a valid target ("System.err") and verify the change
        appender.setTarget("System.err");
        Object errTarget = targetField.get(appender);
        assertEquals("Target should be changed to SystemErr",
                ConsoleAppender.Target.SystemErr, errTarget);

        // 5. set an invalid target and verify that the target remains unchanged
        appender.setTarget("invalid-value");
        Object afterInvalid = targetField.get(appender);
        assertEquals("Invalid value must not change the target",
                ConsoleAppender.Target.SystemErr, afterInvalid);

        // 6. verify that a WarnStatus was added to the context's StatusManager
        Object statusManager = context.getStatusManager(); // type is StatusManager
        // use reflection to obtain the list of recorded statuses
        Method getCopyMethod = statusManager.getClass()
                .getMethod("getCopyOfStatusList");
        @SuppressWarnings("unchecked")
        List<Object> statusList = (List<Object>) getCopyMethod.invoke(statusManager);

        boolean warnFound = false;
        for (Object s : statusList) {
            if (s instanceof WarnStatus) {
                WarnStatus ws = (WarnStatus) s;
                if (ws.getMessage() != null && ws.getMessage().contains("Unexpected target")) {
                    warnFound = true;
                    break;
                }
            }
        }
        assertTrue("A WarnStatus should be recorded for an unexpected target value", warnFound);
    }
}
