package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Create a fresh appender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // --------------------------------------------------------------------
        // 1. Valid target string – the internal 'target' field must be updated.
        // --------------------------------------------------------------------
        appender.setTarget("System.out");

        // Access the private 'target' field via reflection
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object targetValue = targetField.get(appender);

        // The target should now be ConsoleTarget.SystemOut
        assertEquals("Target should be set to SystemOut for a valid value",
                ConsoleTarget.SystemOut, targetValue);

        // --------------------------------------------------------------------
        // 2. Invalid target string – the field must stay unchanged and a
        //    WarnStatus should be recorded.
        // --------------------------------------------------------------------
        appender.setTarget("invalidTarget");

        // The target must remain the previous (valid) value
        Object afterInvalid = targetField.get(appender);
        assertEquals("Target must remain unchanged after an invalid value",
                ConsoleTarget.SystemOut, afterInvalid);

        // Verify that a WarnStatus containing the bad value was added
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean warnFound = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains("invalidTarget")) {
                warnFound = true;
                break;
            }
        }
        assertTrue("A WarnStatus for the invalid target should be present", warnFound);
    }
}
