package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // 1. Verify the default check increment (should be 1 second) when no explicit value is set.
        SizeBasedTriggeringPolicy<Object> defaultPolicy = new SizeBasedTriggeringPolicy<>();
        // start() initializes the default if none was provided
        defaultPolicy.start();
        Duration defaultIncrement = defaultPolicy.getCheckIncrement();
        assertNotNull("Default check increment should not be null after start()", defaultIncrement);
        assertEquals("Default check increment should be 1 second",
                Duration.buildBySeconds(1), defaultIncrement);
        defaultPolicy.stop();

        // 2. Verify that a custom check increment is honoured.
        Duration customIncrement = Duration.buildBySeconds(7); // 7‑second interval
        SizeBasedTriggeringPolicy<Object> customPolicy = new SizeBasedTriggeringPolicy<>();
        customPolicy.setCheckIncrement(customIncrement);
        // start() will keep the custom value (it does not override an already set value)
        customPolicy.start();
        Duration retrievedIncrement = customPolicy.getCheckIncrement();
        assertNotNull("Custom check increment should not be null after start()", retrievedIncrement);
        assertEquals("Custom check increment should match the value set via setCheckIncrement()",
                customIncrement, retrievedIncrement);
        customPolicy.stop();
    }
}
