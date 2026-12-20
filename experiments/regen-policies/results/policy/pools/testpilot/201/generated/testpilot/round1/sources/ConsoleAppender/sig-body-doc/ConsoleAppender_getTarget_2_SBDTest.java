package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_getTarget_2_SBDTest {

    @Test
    public void testGetTarget() {
        // Create a ConsoleAppender instance (raw type to avoid generic complications)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the target should be System.out
        assertEquals("System.out", appender.getTarget());

        // Change the target to System.err using the public setter
        appender.setTarget("System.err");
        // Verify that the getter reflects the new value
        assertEquals("System.err", appender.getTarget());

        // Additionally, ensure the internal enum matches the expected ConsoleTarget
        // (this is not part of the public API but helps confirm correct mapping)
        // The ConsoleAppender stores the target as a ConsoleTarget enum.
        // We can retrieve it via reflection for the purpose of this test.
        try {
            java.lang.reflect.Field targetField = ConsoleAppender.class.getDeclaredField("target");
            targetField.setAccessible(true);
            ConsoleTarget internalTarget = (ConsoleTarget) targetField.get(appender);
            assertEquals(ConsoleTarget.SystemErr, internalTarget);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking internal target: " + e.getMessage());
        }
    }
}
