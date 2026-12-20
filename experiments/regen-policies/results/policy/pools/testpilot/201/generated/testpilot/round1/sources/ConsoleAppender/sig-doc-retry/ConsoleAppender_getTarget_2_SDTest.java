package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SDTest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (raw type is sufficient for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // 1. Verify the default target is "System.out"
        assertEquals("System.out", appender.getTarget());

        // 2. Change the target to System.err and verify the change
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // 3. Set an invalid target; ConsoleAppender should keep the previous valid target
        appender.setTarget("invalid-target");
        // The target should remain "System.err" because the invalid value is ignored.
        assertEquals("System.err", appender.getTarget());
    }
}
