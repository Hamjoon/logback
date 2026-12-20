package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_STest {

    @Test
    public void testGetTarget() {
        // Create a new ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be System.out
        String defaultTarget = appender.getTarget();
        assertEquals("Default target should be System.out",
                ConsoleTarget.SYSTEM_OUT.getName(), defaultTarget);

        // Change the target to System.err and verify the getter reflects the change
        appender.setTarget(ConsoleTarget.SYSTEM_ERR.getName());
        String newTarget = appender.getTarget();
        assertEquals("After setting, target should be System.err",
                ConsoleTarget.SYSTEM_ERR.getName(), newTarget);
    }
}
