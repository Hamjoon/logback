package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SDTest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (generic type is not relevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // 1. Verify the default target is "System.out"
        assertEquals("System.out", appender.getTarget());

        // 2. Change the target to System.err using the enum overload (converted to String) and verify
        appender.setTarget(ConsoleTarget.SystemErr.toString());
        assertEquals("System.err", appender.getTarget());

        // 3. Change the target back to System.out using the String overload and verify
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());
    }
}
