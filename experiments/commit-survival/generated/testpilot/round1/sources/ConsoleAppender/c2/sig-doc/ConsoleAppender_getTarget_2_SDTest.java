package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SDTest {

    @Test
    public void testGetTarget() {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be "System.out"
        assertEquals("System.out", appender.getTarget());

        // Change the target to System.err and verify the getter reflects the change
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // Setting an invalid target should fall back to the default ("System.out")
        appender.setTarget("invalid-target");
        assertEquals("System.out", appender.getTarget());
    }
}
