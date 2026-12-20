package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_STest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (generic type is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be System.out
        assertEquals("System.out", appender.getTarget());

        // Change the target to System.err and verify the getter reflects the change
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // Reset to System.out and verify again
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());
    }
}
