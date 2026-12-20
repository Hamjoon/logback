package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_STest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (raw type is sufficient for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be System.out
        assertEquals("System.out", appender.getTarget());

        // Change the target to System.err using the ConsoleTarget enum
        appender.setTarget(ConsoleTarget.SystemErr.getName());

        // Verify that getTarget reflects the new value
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());
    }
}
