package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_STest {

    /**
     * A minimal concrete implementation that exposes the protected {@code add}
     * method so that we can populate the tracker for testing.
     */
    private static class DummyTracker extends AbstractComponentTracker<Object> {
        void addComponent(String key, Object component) {
            super.add(key, component);
        }
    }

    @Test
    public void testFind() {
        DummyTracker tracker = new DummyTracker();

        // Prepare test data
        String existingKey = "existing";
        Object expectedComponent = new Object();

        // Populate the tracker
        tracker.addComponent(existingKey, expectedComponent);

        // 1. find should return the component that was added
        Object actual = tracker.find(existingKey);
        assertSame("find should return the exact component that was added", expectedComponent, actual);

        // 2. find should return null for an unknown key
        assertNull("find should return null for a key that was never added", tracker.find("unknown"));

        // 3. find should return null when the key itself is null (the contract of the map)
        assertNull("find should return null when the key is null", tracker.find(null));

        // 4. Using Hamcrest for an additional style check (optional but demonstrates usage)
        assertThat("find should return the expected component", tracker.find(existingKey), Matchers.sameInstance(expectedComponent));
    }
}
