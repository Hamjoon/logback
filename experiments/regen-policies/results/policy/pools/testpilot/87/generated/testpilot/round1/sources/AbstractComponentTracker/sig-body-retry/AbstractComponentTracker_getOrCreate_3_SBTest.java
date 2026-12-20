package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_SBTest {

    /**
     * Concrete tracker used for the test. It creates simple String components
     * and exposes the protected {@code liveMap} for verification.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Simple deterministic component so we can assert on it.
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String key) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /** Expose the live map for assertions (raw type to avoid visibility of private Entry). */
        @SuppressWarnings("unchecked")
        Map<String, ?> getLiveMap() {
            return (Map<String, ?>) liveMap;
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        // First call – key does not exist, a new component should be created.
        String first = tracker.getOrCreate("foo", 10L);
        assertEquals("component-foo", first);
        assertThat(tracker.getLiveMap().size(), Matchers.is(1));
        assertTrue(tracker.getLiveMap().containsKey("foo"));

        // Second call – same key, component must be reused and timestamp updated.
        String second = tracker.getOrCreate("foo", 20L);
        assertSame("Component should be reused for the same key", first, second);
        // The map must still contain exactly one entry.
        assertThat(tracker.getLiveMap().size(), Matchers.is(1));
    }
}
