package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SBTest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (raw type is acceptable for the test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Verify the default target is System.out
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // Change the target to System.err and verify the getter reflects the change
        appender.setTarget(ConsoleTarget.SystemErr.getName());
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());
    }
}
