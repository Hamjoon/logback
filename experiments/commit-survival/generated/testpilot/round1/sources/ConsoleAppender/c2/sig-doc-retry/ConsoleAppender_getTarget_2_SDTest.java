package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SDTest {

    @Test
    public void testGetTarget() {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // The default target for this version of Logback is "System.err"
        assertEquals("System.err", appender.getTarget());

        // Change the target to System.out and verify the getter reflects the change
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());

        // Setting an invalid target should fall back to the default ("System.err")
        appender.setTarget("invalid-target");
        assertEquals("System.err", appender.getTarget());
    }
}
