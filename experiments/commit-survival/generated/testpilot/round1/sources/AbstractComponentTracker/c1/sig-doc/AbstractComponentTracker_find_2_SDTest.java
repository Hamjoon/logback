package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SDTest {

    /**
     * Simple concrete tracker that exposes the protected {@code add} method
     * so that we can exercise {@code find}.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        void addComponent(String key, String component) {
            super.add(key, component);
        }
    }

    @Test
    public void testFind() {
        // arrange
        StringTracker tracker = new StringTracker();
        String key = "myKey";
        String value = "myComponent";

        // act – add a component and then look it up
        tracker.addComponent(key, value);
        String found = tracker.find(key);

        // assert – the component is found correctly
        assertThat("Component should be found for existing key", found, Matchers.is(value));

        // act – look up a non‑existent key
        String missing = tracker.find("unknownKey");

        // assert – the result must be null
        assertNull("Component should be null for unknown key", missing);
    }
}
