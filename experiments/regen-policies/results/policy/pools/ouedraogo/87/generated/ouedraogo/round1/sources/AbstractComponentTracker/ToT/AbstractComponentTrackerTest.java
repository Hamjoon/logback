package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {
        // keep track of components that have been processed prior to removal
        final List<String> removed = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removed.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // make component named "stale" appear stale
            return "component-stale".equals(c);
        }
    }

    private StringComponentTracker tracker;
    private long baseTime;

    @Before
    public void setUp() {
        tracker = new StringComponentTracker();
        baseTime = System.currentTimeMillis();
        // use default timeout (DEFAULT_TIMEOUT) – the abstract class defines it via the interface,
        // but we can rely on the default value (0) for most tests and set explicit ones when needed.
        tracker.setTimeout(5 * CoreConstants.MILLIS_IN_ONE_SECOND); // 5 seconds timeout
    }

    @Test
    public void testGetOrCreateAndFind() {
        String key = "k1";
        String component = tracker.getOrCreate(key, baseTime);
        assertEquals("component-" + key, component);
        assertEquals(1, tracker.getComponentCount());

        // find should return the same instance
        String found = tracker.find(key);
        assertSame(component, found);

        // requesting the same key again should not create a new component
        String component2 = tracker.getOrCreate(key, baseTime + 1000);
        assertSame(component, component2);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testEndOfLifeMovesToLingerers() {
        String key = "k2";
        tracker.getOrCreate(key, baseTime);
        assertTrue(tracker.allKeys().contains(key));
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);
        // after endOfLife the key is still present (now in lingerers)
        assertTrue(tracker.allKeys().contains(key));
        // liveMap should be empty, lingerersMap should have one entry
        assertEquals(0, tracker.liveMap.size());
        assertEquals(1, tracker.lingerersMap.size());
    }

    @Test
    public void testRemoveStaleComponentsByTimeout() {
        String key = "k3";
        tracker.getOrCreate(key, baseTime);
        // move time forward beyond the configured timeout
        long later = baseTime + tracker.getTimeout() + 1000;
        // first call is ignored because it is too soon (lastCheck = 0)
        tracker.removeStaleComponents(later - 500);
        assertEquals(1, tracker.getComponentCount());

        // second call passes the wait interval and should remove the stale entry
        tracker.removeStaleComponents(later);
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removed.contains("component-" + key));
    }

    @Test
    public void testRemoveStaleComponentsByLingering() {
        String key = "k4";
        tracker.getOrCreate(key, baseTime);
        tracker.endOfLife(key); // moves to lingerers

        // before lingering timeout nothing is removed
        long beforeLingering = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT - 1000;
        tracker.removeStaleComponents(beforeLingering);
        assertEquals(1, tracker.getComponentCount());

        // after lingering timeout the component should be removed
        long afterLingering = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT + 1000;
        // need to wait at least WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        tracker.removeStaleComponents(afterLingering);
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removed.contains("component-" + key));
    }

    @Test
    public void testRemoveStaleComponentsByExcedent() {
        // set max components to 2
        tracker.setMaxComponents(2);
        tracker.setTimeout(10 * CoreConstants.MILLIS_IN_ONE_SECOND); // long timeout to avoid timeout removal

        // add three components
        tracker.getOrCreate("a", baseTime);
        tracker.getOrCreate("b", baseTime + 10);
        tracker.getOrCreate("c", baseTime + 20);
        assertEquals(3, tracker.getComponentCount());

        // trigger removal (must pass the interval guard)
        long now = baseTime + 2000; // > 1 second after lastCheck (which is 0)
        tracker.removeStaleComponents(now);

        // Only the oldest (access‑order) entry should have been removed
        assertEquals(2, tracker.getComponentCount());
        assertFalse(tracker.allKeys().contains("a"));
        assertTrue(tracker.removed.contains("component-a"));
    }

    @Test
    public void testRemoveStaleComponentsByComponentStaleFlag() {
        String key = "stale";
        tracker.getOrCreate(key, baseTime);
        // component "stale" is considered stale by isComponentStale()
        long now = baseTime + 1000;
        tracker.removeStaleComponents(now);
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removed.contains("component-stale"));
    }

    @Test
    public void testAllKeysAndAllComponents() {
        tracker.getOrCreate("x", baseTime);
        tracker.getOrCreate("y", baseTime);
        tracker.endOfLife("x");

        Set<String> keys = tracker.allKeys();
        assertEquals(new HashSet<>(Arrays.asList("x", "y")), keys);

        Collection<String> components = tracker.allComponents();
        assertEquals(2, components.size());
        assertTrue(components.contains("component-x"));
        assertTrue(components.contains("component-y"));
    }

    @Test
    public void testEntryEqualsAndHashCode() {
        AbstractComponentTracker.Entry<String> e1 = new AbstractComponentTracker.Entry<>("k", "v", 0);
        AbstractComponentTracker.Entry<String> e2 = new AbstractComponentTracker.Entry<>("k", "v", 100);
        AbstractComponentTracker.Entry<String> e3 = new AbstractComponentTracker.Entry<>("k", "different", 0);
        AbstractComponentTracker.Entry<String> e4 = new AbstractComponentTracker.Entry<>("other", "v", 0);

        // equality is based on key and component only
        assertEquals(e1, e2);
        assertNotEquals(e1, e3);
        assertNotEquals(e1, e4);
        assertEquals(e1.hashCode(), e2.hashCode());
    }

    @Test
    public void testTimeoutAndMaxComponentsSetters() {
        tracker.setTimeout(12345L);
        assertEquals(12345L, tracker.getTimeout());

        tracker.setMaxComponents(77);
        assertEquals(77, tracker.getMaxComponents());
    }

    @Test
    public void testRemoveStaleComponentsTooSoonIsNoOp() {
        String key = "early";
        tracker.getOrCreate(key, baseTime);
        // first call with now less than 1 second after lastCheck (which is 0)
        tracker.removeStaleComponents(500); // too soon
        assertEquals(1, tracker.getComponentCount());

        // second call still too soon (now still < 1000)
        tracker.removeStaleComponents(800);
        assertEquals(1, tracker.getComponentCount());

        // now pass the interval
        tracker.removeStaleComponents(1500);
        // component still present because timeout not reached
        assertEquals(1, tracker.getComponentCount());
    }
}
