package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;               // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SBDTest {

    @Test
    public void testSetTarget() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a ConsoleAppender with a non‑null StatusManager
        // -----------------------------------------------------------------
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        // The StatusManager is created by the Context; without a context it is null.
        ContextBase context = new ContextBase();
        appender.setContext(context);
        // Starting the appender is not strictly required for the target logic,
        // but it guarantees that internal structures (including the StatusManager)
        // are fully initialised.
        appender.start();

        // -----------------------------------------------------------------
        // 2. Valid value "System.out"
        // -----------------------------------------------------------------
        appender.setTarget("System.out");

        // Verify that the internal target field was set to ConsoleTarget.SystemOut
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object targetValue = targetField.get(appender);
        assertEquals("Target should be SystemOut for \"System.out\"",
                ConsoleTarget.SystemOut, targetValue);

        // -----------------------------------------------------------------
        // 3. Valid value "System.err"
        // -----------------------------------------------------------------
        appender.setTarget("System.err");
        targetValue = targetField.get(appender);
        assertEquals("Target should be SystemErr for \"System.err\"",
                ConsoleTarget.SystemErr, targetValue);

        // -----------------------------------------------------------------
        // 4. Invalid value – should leave target unchanged and add a WarnStatus
        // -----------------------------------------------------------------
        // Capture the current number of statuses before the invalid call
        int statusCountBefore = appender.getStatusManager()
                                         .getCopyOfStatusList()
                                         .size();

        appender.setTarget("invalid-target");

        // Target must remain the last valid value (SystemErr)
        targetValue = targetField.get(appender);
        assertEquals("Target must stay unchanged after an invalid value",
                ConsoleTarget.SystemErr, targetValue);

        // A new WarnStatus must have been added
        List<Status> statuses = appender.getStatusManager()
                                         .getCopyOfStatusList();
        assertEquals("Exactly one new status should be added for the invalid target",
                statusCountBefore + 1, statuses.size());

        Status lastStatus = statuses.get(statuses.size() - 1);
        assertTrue("The added status must be a WarnStatus",
                lastStatus instanceof WarnStatus);
        assertTrue("WarnStatus message should mention the invalid value",
                lastStatus.getMessage().contains("invalid-target"));
    }
}
