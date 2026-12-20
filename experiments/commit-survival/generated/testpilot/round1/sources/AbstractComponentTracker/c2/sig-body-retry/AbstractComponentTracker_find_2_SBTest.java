package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBTest {

    /**
     * Uses the concrete {@link ComponentTracker} implementation provided by
     * Logback instead of trying to implement the abstract methods ourselves.
     */
    @Test
    public void testFind() {
        // Concrete tracker that already implements all required abstract methods.
        ComponentTracker<Object> tracker = new ComponentTracker<>();

        // Prepare a distinct component and associate it with a key.
        Object component = new Object();
        String key = "uniqueKey";

        // Initially, find should return null for any key.
        assertNull("find should return null when tracker is empty", tracker.find(key));

        // Add the component/key pair.
        tracker.add(component, key);

        // The same key should now retrieve the exact component instance.
        Object found = tracker.find(key);
        assertThat("find should return the component associated with the key",
                found, Matchers.sameInstance(component));

        // A different, unknown key must still return null.
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
