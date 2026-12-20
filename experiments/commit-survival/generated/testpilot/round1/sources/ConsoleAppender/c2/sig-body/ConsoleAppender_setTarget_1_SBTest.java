package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // ---------- valid target ----------
        ConsoleAppender<Object> validAppender = new ConsoleAppender<>();
        // a Context is required for the internal StatusManager
        validAppender.setContext(new ContextBase());

        // use a valid target name (case‑insensitive, trimmed)
        validAppender.setTarget("  System.out  ");

        // reflectively obtain the protected 'target' field
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object targetValue = targetField.get(validAppender);
        assertNotNull("target field should be set for a valid value", targetValue);
        assertTrue("target field should be a ConsoleTarget", targetValue instanceof ConsoleTarget);
        assertEquals("target should be SystemOut", ConsoleTarget.SystemOut, targetValue);

        // ---------- invalid target ----------
        ConsoleAppender<Object> invalidAppender = new ConsoleAppender<>();
        invalidAppender.setContext(new ContextBase());

        // invoke with an unknown target name
        String badName = "unknownTarget";
        invalidAppender.setTarget(badName);

        // the target field must remain null
        Object badTarget = targetField.get(invalidAppender);
        assertNull("target field should stay null for an invalid value", badTarget);

        // a WarnStatus should have been added to the status manager
        List<Status> statusList = invalidAppender.getStatusManager().getCopyOfStatusList();
        assertFalse("status list should contain at least one entry", statusList.isEmpty());

        // find a WarnStatus whose message mentions the bad target name
        boolean foundWarn = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains(badName)) {
                foundWarn = true;
                break;
            }
        }
        assertTrue("A WarnStatus mentioning the invalid target should be present", foundWarn);
    }
}
