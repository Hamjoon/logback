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
        AbstractComponentTracker tracker = new AbstractComponentTracker() {};

        // Initially the set of keys must be empty.
        Set<String> initialKeys = tracker.allKeys();
        assertTrue("Initial key set should be empty", initialKeys.isEmpty());

        // Add two components with distinct keys.
        String key1 = "firstKey";
        String key2 = "secondKey";
        Object component1 = new Object();
        Object component2 = new Object();

        tracker.addComponent(key1, component1);
        tracker.addComponent(key2, component2);

        // Verify that both keys are present.
        Set<String> keysAfterAdd = tracker.allKeys();
        assertEquals("There should be exactly two keys after addition", 2, keysAfterAdd.size());
        assertThat("Keys should contain both added keys", keysAfterAdd,
                Matchers.containsInAnyOrder(key1, key2));

        // Remove one key and verify the set updates accordingly.
        tracker.removeComponent(key1);
        Set<String> keysAfterRemove = tracker.allKeys();
        assertEquals("There should be exactly one key after removal", 1, keysAfterRemove.size());
        assertTrue("Remaining key set should contain the second key", keysAfterRemove.contains(key2));
        assertFalse("Remaining key set should not contain the removed key", keysAfterRemove.contains(key1));
    }
}
