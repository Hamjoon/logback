package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#allKeys()}.
 */
public class AbstractComponentTracker_allKeys_6_STest {

    @Test
    public void testAllKeys() {
        // Create a concrete instance of the abstract class via an anonymous subclass.
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            // Simple implementation – nothing is ever considered stale.
            @Override
            protected boolean isComponentStale(Object component) {
                return false;
            }
        };

        // Initially the tracker should contain no keys.
        assertTrue("Tracker should start empty", tracker.allKeys().isEmpty());

        // Add a couple of components.
        String key1 = "firstKey";
        String key2 = "secondKey";
        tracker.addComponent(key1, new Object());
        tracker.addComponent(key2, "someValue");

        // Verify that allKeys returns exactly the two keys we added.
        assertThat("Tracker should contain both keys after addition",
                tracker.allKeys(),
                Matchers.<String>containsInAnyOrder(key1, key2));

        // Remove one key and verify the set updates accordingly.
        tracker.removeComponent(key1);
        assertThat("Tracker should contain only the remaining key after removal",
                tracker.allKeys(),
                Matchers.<String>contains(key2));
    }
}
