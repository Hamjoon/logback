package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultShutdownHook_getDelay_1_STest {

    @Test
    public void testGetDelay() {
        // instantiate the hook
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // verify the default delay (Logback defines it as 0 ms)
        Duration defaultDelay = hook.getDelay();
        assertNotNull("Default delay should not be null", defaultDelay);
        assertEquals("Default delay should be 0 ms",
                new Duration(0L, "ms"), defaultDelay);

        // set a new delay and verify that getDelay returns the new value
        Duration newDelay = new Duration(500L, "ms");
        hook.setDelay(newDelay);
        assertEquals("After setting, getDelay should return the new value",
                newDelay, hook.getDelay());
    }
}
