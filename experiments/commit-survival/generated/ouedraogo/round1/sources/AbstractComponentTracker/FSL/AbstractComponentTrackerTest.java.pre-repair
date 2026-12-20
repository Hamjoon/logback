package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Before;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {

        /** records components passed to {@link #processPriorToRemoval(String)} */
        final List<String> removedComponents = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component based on the key
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // for the majority of tests we consider components never stale on their own
            return false;
        }
    }

    private StringComponentTracker tracker;
    private long baseTime;

    @Before
    public void setUp() {
        tracker = new StringComponentTracker();
        baseTime = System.currentTimeMillis();
    }

    @Test
    public void testGetOrCreateAndFind() {
        String key = "alpha";
        String comp = tracker.getOrCreate(key, baseTime);
        assertEquals("component-alpha", comp);
        assertEquals(comp, tracker.find(key));

        // calling getOrCreate again updates timestamp but returns same instance
        String comp2 = tracker.getOrCreate(key, baseTime + 100);
        assertSame(comp, comp2);
        assertEquals(comp, tracker.find(key));
    }

    @Test
    public void testEndOfLifeMovesToLingerers() {
        String key = "beta";
        tracker.getOrCreate(key, baseTime);
        assertTrue(tracker.allKeys().contains(key));
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);
        // still findable (searches both maps)
        assertEquals("component-beta", tracker.find(key));
        // key must be present in allKeys()
        assertTrue(tracker.allKeys().contains(key));

        // component should now be in lingerersMap (cannot be directly accessed,
        // but we can verify via removal after lingering timeout)
        long afterLingering = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(afterLingering);
        assertNull(tracker.find(key));
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.removedComponents, hasItem("component-beta"));
    }

    @Test
    public void testRemovalByTimeout() {
        // set a short timeout (1 second)
        tracker.setTimeout(1000L);
        String key = "gamma";
        long oldTimestamp = baseTime - 2000L; // 2 seconds old
        tracker.getOrCreate(key, oldTimestamp);

        // ensure component exists before removal
        assertEquals("component-gamma", tracker.find(key));
        assertEquals(1, tracker.getComponentCount());

        // invoke removal (enough time has passed)
        tracker.removeStaleComponents(baseTime);
        assertNull(tracker.find(key));
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.removedComponents, hasItem("component-gamma"));
    }

    @Test
    public void testRemovalByExcedent() {
        // limit to 2 components
        tracker.setMaxComponents(2);
        tracker.getOrCreate("one", baseTime);
        tracker.getOrCreate("two", baseTime);
        tracker.getOrCreate("three", baseTime);

        // At this point liveMap holds 3 entries, exceeding maxComponents
        assertEquals(3, tracker.getComponentCount());

        // First removal iteration should prune the oldest entry ("one")
        tracker.removeStaleComponents(baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS);
        assertNull(tracker.find("one"));
        assertNotNull(tracker.find("two"));
        assertNotNull(tracker.find("three"));
        assertEquals(2, tracker.getComponentCount());
        assertThat(tracker.removedComponents, hasItem("component-one"));
    }

    @Test
    public void testRemovalTooSoonSkipsIteration() {
        // configure a stale component
        tracker.setTimeout(0L); // immediate timeout
        String key = "delta";
        tracker.getOrCreate(key, baseTime - 1000L);

        // First removal should happen
        tracker.removeStaleComponents(baseTime);
        assertNull(tracker.find(key));
        assertThat(tracker.removedComponents, hasItem("component-delta"));

        // Reset removed list for clarity
        tracker.removedComponents.clear();

        // Add another component that would be stale
        String key2 = "epsilon";
        tracker.getOrCreate(key2, baseTime - 1000L);

        // Call removal again too early (less than WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS)
        long tooSoon = baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 200;
        tracker.removeStaleComponents(tooSoon);

        // Component must still be present and no removal recorded
        assertNotNull(tracker.find(key2));
        assertTrue(tracker.removedComponents.isEmpty());
    }

    @Test
    public void testAllKeysAndAllComponents() {
        tracker.getOrCreate("k1", baseTime);
        tracker.getOrCreate("k2", baseTime);
        tracker.endOfLife("k1"); // move k1 to lingerers

        Set<String> keys = tracker.allKeys();
        Collection<String> components = tracker.allComponents();

        assertThat(keys, containsInAnyOrder("k1", "k2"));
        assertThat(components, containsInAnyOrder("component-k1", "component-k2"));
    }

    @Test
    public void testGetComponentCountReflectsBothMaps() {
        tracker.getOrCreate("live", baseTime);
        tracker.getOrCreate("anotherLive", baseTime);
        tracker.endOfLife("live"); // moves one to lingerers
        assertEquals(2, tracker.getComponentCount());
    }

    @Test
    public void testSettersAffectBehaviour() {
        // Change timeout and maxComponents and verify they are used
        tracker.setTimeout(500L);
        tracker.setMaxComponents(1);

        tracker.getOrCreate("a", baseTime);
        tracker.getOrCreate("b", baseTime);

        // Exceeding maxComponents, removal should occur on next iteration
        tracker.removeStaleComponents(baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS);
        assertEquals(1, tracker.getComponentCount());

        // Verify that the remaining component is the most recently accessed ("b")
        assertNull(tracker.find("a"));
        assertNotNull(tracker.find("b"));
    }

    @Test
    public void testEntryEqualsHashCodeToStringViaReflection() throws Exception {
        // Access the private static Entry class reflectively
        Class<?> entryClass = AbstractComponentTracker.Entry.class;
        java.lang.reflect.Constructor<?> ctor = entryClass.getDeclaredConstructor(String.class, Object.class, long.class);
        ctor.setAccessible(true);

        Object e1 = ctor.newInstance("key1", "value1", 0L);
        Object e2 = ctor.newInstance("key1", "value1", 123L); // timestamp differs, but equality ignores it
        Object e3 = ctor.newInstance("key2", "value1", 0L);
        Object e4 = ctor.newInstance("key1", "value2", 0L);

        // equals
        assertTrue(e1.equals(e2));
        assertFalse(e1.equals(e3));
        assertFalse(e1.equals(e4));

        // hashCode based on key
        assertEquals(e1.hashCode(), e2.hashCode());
        assertNotEquals(e1.hashCode(), e3.hashCode());

        // toString format
        String s = e1.toString();
        assertThat(s, containsString("key1"));
        assertThat(s, containsString("value1"));
        assertThat(s, startsWith("("));
        assertThat(s, endsWith(")"));
    }
}
