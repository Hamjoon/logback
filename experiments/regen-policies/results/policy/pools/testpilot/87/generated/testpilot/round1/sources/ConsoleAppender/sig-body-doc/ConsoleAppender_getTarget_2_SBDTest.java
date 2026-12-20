package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SBDTest {

    @Test
    public void testGetTarget() {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be System.out
        assertEquals("System.out", appender.getTarget());

        // Change the target to System.err using the public setter
        appender.setTarget("System.err");

        // Verify that the getter now reflects the new target
        assertEquals("System.err", appender.getTarget());

        // Reset back to System.out and verify again
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());
    }
}
