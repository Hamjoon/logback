package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.lang.reflect.Field;

public class AbstractComponentTracker_endOfLife_4_STest {

    @Test
    public void testEndOfLife() throws Exception {
        // Create a concrete instance of the abstract class
        AbstractComponentTracker tracker = new AbstractComponentTracker() {};

        // Access the private 'components' map via reflection
        Field componentsField = AbstractComponentTracker.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) componentsField.get(tracker);

        // Initially the map must be empty
        assertTrue("components map should start empty", components.isEmpty());

        // Register a component
        String key = "testKey";
        Object component = new Object();
        tracker.startOfLife(key, component);

        // Verify the component was added
        assertThat("components map should contain the key after startOfLife", components, Matchers.hasKey(key));
        assertEquals("Stored component should be the same instance", component, components.get(key));

        // End the life of the registered component
        tracker.endOfLife(key);

        // Verify the component was removed
        assertThat("components map should no longer contain the key after endOfLife", components, Matchers.not(Matchers.hasKey(key)));
        assertTrue("components map should be empty after removal", components.isEmpty());

        // Calling endOfLife with an unknown key must be a no‑op and not throw
        tracker.endOfLife("unknownKey");
        assertTrue("components map should remain empty after unknown key", components.isEmpty());

        // Calling endOfLife with a null key must not throw and must leave the map unchanged
        try {
            tracker.endOfLife(null);
        } catch (Exception e) {
            fail("endOfLife(null) should not throw any exception, but got: " + e);
        }
        assertTrue("components map should still be empty after null key", components.isEmpty());
    }
}
