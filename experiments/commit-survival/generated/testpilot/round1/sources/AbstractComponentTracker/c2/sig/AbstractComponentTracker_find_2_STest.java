package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AbstractComponentTracker_find_2_STest {

    @Test
    public void testFind() {
        // Create a concrete tracker for String components where the component name is the string itself
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {
            @Override
            protected String getComponentName(String component) {
                return component;
            }
        };

        // Add a known component
        String component = "myComponent";
        tracker.add(component);

        // 1. Finding an existing component should return the component itself
        String found = tracker.find("myComponent");
        assertEquals("The tracker should return the component that was added", component, found);

        // 2. Finding a non‑existent key should return null
        assertNull("Finding an unknown key must return null", tracker.find("unknown"));

        // 3. Finding with a null key should also return null (defensive behavior)
        assertNull("Finding with a null key must return null", tracker.find(null));
    }
}
