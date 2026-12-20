package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SBTest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (generic type is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // 1. Verify the default target is System.out
        assertEquals("System.out", appender.getTarget());

        // 2. Change the target using the String‑based setter and verify
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // 3. Change the target back using the enum‑based value (converted to String) and verify
        appender.setTarget(ConsoleTarget.SystemOut.toString());
        assertEquals("System.out", appender.getTarget());
    }
}
