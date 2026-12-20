package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_STest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (raw type is sufficient for the test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // 1. Verify the default target is System.out
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // 2. Change the target to System.err and verify
        appender.setTarget(ConsoleTarget.SystemErr.getName());
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());

        // 3. Set an arbitrary custom target and verify that the appender falls back to System.err
        // (ConsoleAppender treats unknown targets as System.err)
        String customTarget = "CUSTOM_TARGET";
        appender.setTarget(customTarget);
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());
    }
}
