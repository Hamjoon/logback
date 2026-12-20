package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link AbstractComponentTracker#allKeys()}.
 */
public class AbstractComponentTracker_allKeys_6_STest {

    @Test
    public void testAllKeys() {
        // Create a concrete instance of the abstract class.
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            // AbstractComponentTracker defines a hook that we can ignore for this test.
            @Override
            protected void componentRemoved(String key, Object component) {
                // no‑op
            }
        };

        // Populate the tracker with a few components.
        tracker.addComponent("alpha", new Object());
        tracker.addComponent("beta", new Object());
        tracker.addComponent("gamma", new Object());

        // Retrieve the set of keys.
        Set<String> keys = tracker.allKeys();

        // Verify that all expected keys are present.
        assertEquals("Expected three keys in the set", 3, keys.size());
        assertThat("Keys should contain exactly the added identifiers",
                keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Verify that the returned set reflects subsequent modifications.
        tracker.removeComponent("beta");
        assertFalse("Removed key should no longer be present", keys.contains("beta"));
        assertEquals("Set size should shrink after removal", 2, keys.size());
    }
}
