package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTracker_find_2_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that tracks {@link String} components.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        // No additional behaviour required for the test.
    }

    @Test
    public void testFind() {
        TestTracker tracker = new TestTracker();

        // 1. When the key is unknown, find must return null.
        assertNull("find should return null for a key that has not been added",
                tracker.find("unknown-key"));

        // 2. Add a component and verify that find returns it.
        String key = "myKey";
        String component = "myComponent";
        tracker.add(key, component);

        assertThat("find should return the component associated with the key",
                tracker.find(key), is(component));

        // 3. A different, non‑existent key must still yield null.
        assertNull("find should still return null for another unknown key",
                tracker.find("another-unknown"));
    }
}
