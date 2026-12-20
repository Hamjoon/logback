package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SBDTest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (raw type is sufficient for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be System.out
        assertEquals("System.out", appender.getTarget());

        // Change the target to System.err and verify the getter reflects the change
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // Reset to the default value and verify again
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());
    }
}
