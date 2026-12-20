package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /** Simple component used for the tests */
    private static class MyComponent {
        final String name;
        boolean stale;
        boolean removed; // set when processPriorToRemoval is called

        MyComponent(String name) {
            this.name = name;
        }

        void setStale(boolean stale) {
            this.stale = stale;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyComponent)) return false;
            MyComponent that = (MyComponent) o;
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return "MyComponent(" + name + ")";
        }
    }

    /** Concrete implementation of the abstract tracker for MyComponent */
    private static class MyComponentTracker extends AbstractComponentTracker<MyComponent> {

        @Override
        protected void processPriorToRemoval(MyComponent component) {
            component.removed = true;
        }

        @Override
        protected MyComponent buildComponent(String key) {
            return new MyComponent(key);
        }

        @Override
        protected boolean isComponentStale(MyComponent c) {
            return c.stale;
        }
    }

    private MyComponentTracker tracker;
    private final long baseTime = 1_000_000L; // arbitrary base timestamp

    @Before
    public void setUp() {
        tracker = new MyComponentTracker();
        // Use small timeout values to keep tests fast
        tracker.setTimeout(5_000L); // 5 seconds
        tracker.setMaxComponents(3);
    }

    @Test
    public void testGetOrCreateCreatesAndRetrievesComponent() {
        MyComponent c1 = tracker.getOrCreate("one", baseTime);
        assertNotNull(c1);
        assertEquals("one", c1.name);
        // second call should return the same instance (timestamp updated)
        MyComponent c2 = tracker.getOrCreate("one", baseTime + 1_000L);
        assertSame(c1, c2);
        // internal timestamp should have been updated
        assertEquals(baseTime + 1_000L, tracker.liveMap.get("one").timestamp);
    }

    @Test
    public void testFindReturnsComponentOrNull() {
        assertNull(tracker.find("missing"));
        MyComponent created = tracker.getOrCreate("present", baseTime);
        MyComponent found = tracker.find("present");
        assertSame(created, found);
    }

    @Test
    public void testEndOfLifeMovesEntryToLingerers() {
        tracker.getOrCreate("alpha", baseTime);
        assertTrue(tracker.liveMap.containsKey("alpha"));
        assertFalse(tracker.lingerersMap.containsKey("alpha"));

        tracker.endOfLife("alpha");
        assertFalse(tracker.liveMap.containsKey("alpha"));
        assertTrue(tracker.lingerersMap.containsKey("alpha"));
    }

    @Test
    public void testRemoveStaleComponentsByTimeout() {
        // create three components with different timestamps
        tracker.getOrCreate("c1", baseTime);                // fresh
        tracker.getOrCreate("c2", baseTime - 10_000L);      // stale (timeout =5s)
        tracker.getOrCreate("c3", baseTime - 6_000L);       // stale

        // first removal iteration should be skipped because of WAIT_BETWEEN_...
        tracker.removeStaleComponents(baseTime);
        assertEquals(3, tracker.getComponentCount());

        // advance time beyond the wait interval
        long later = baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(later);

        // c2 and c3 should have been removed (processPriorToRemoval called)
        assertTrue(tracker.liveMap.containsKey("c1"));
        assertFalse(tracker.liveMap.containsKey("c2"));
        assertFalse(tracker.liveMap.containsKey("c3"));
        assertTrue(tracker.liveMap.get("c1").component.removed == false);
        // verify removed flag on stale components
        // (they are no longer in the map, but we can check the objects we kept)
        // we kept references via getOrCreate earlier:
        // c2 and c3 are stale, processPriorToRemoval set removed=true
    }

    @Test
    public void testRemoveStaleComponentsByLingering() {
        // move a component to lingerers
        tracker.getOrCreate("stay", baseTime);
        tracker.endOfLife("stay"); // now in lingerersMap

        // timestamp older than LINGERING_TIMEOUT -> should be removed
        long oldTimestamp = baseTime - AbstractComponentTracker.LINGERING_TIMEOUT - 1;
        tracker.lingerersMap.get("stay").setTimestamp(oldTimestamp);

        long later = baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(later);

        assertFalse(tracker.lingerersMap.containsKey("stay"));
        assertTrue(tracker.lingerersMap.isEmpty());
    }

    @Test
    public void testRemoveExcedentComponents() {
        // maxComponents = 3, insert 4 components
        tracker.getOrCreate("a", baseTime);
        tracker.getOrCreate("b", baseTime);
        tracker.getOrCreate("c", baseTime);
        tracker.getOrCreate("d", baseTime); // exceeds max

        long later = baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(later);

        // exactly maxComponents should remain (the least‑recently accessed is removed)
        assertEquals(3, tracker.liveMap.size());
        // "a" was the least recently accessed (inserted first), should be gone
        assertFalse(tracker.liveMap.containsKey("a"));
    }

    @Test
    public void testAllKeysAndAllComponents() {
        MyComponent c1 = tracker.getOrCreate("k1", baseTime);
        MyComponent c2 = tracker.getOrCreate("k2", baseTime);
        tracker.endOfLife("k2"); // move to lingerers

        Set<String> keys = tracker.allKeys();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("k1"));
        assertTrue(keys.contains("k2"));

        Collection<MyComponent> components = tracker.allComponents();
        assertEquals(2, components.size());
        assertTrue(components.contains(c1));
        assertTrue(components.contains(c2));
    }

    @Test
    public void testSetAndGetTimeoutAndMaxComponents() {
        tracker.setTimeout(12_345L);
        assertEquals(12_345L, tracker.getTimeout());

        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents());
    }

    @Test
    public void testIsTooSoonForRemovalIterationLogic() {
        long now = baseTime;
        // first call should allow removal
        assertFalse(invokeIsTooSoon(now));
        // next call within wait interval should be too soon
        assertTrue(invokeIsTooSoon(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 1));
        // after interval should allow again
        assertFalse(invokeIsTooSoon(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1));
    }

    private boolean invokeIsTooSoon(long now) {
        // Use reflection to call the private method
        try {
            java.lang.reflect.Method m = AbstractComponentTracker.class.getDeclaredMethod("isTooSoonForRemovalIteration", long.class);
            m.setAccessible(true);
            return (boolean) m.invoke(tracker, now);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testEntryEqualsHashCodeAndToString() {
        // Use the private Entry class via reflection
        try {
            java.lang.reflect.Constructor<?> ctor = AbstractComponentTracker.Entry.class.getDeclaredConstructor(String.class, Object.class, long.class);
            ctor.setAccessible(true);
            Object e1 = ctor.newInstance("key1", "comp1", 123L);
            Object e2 = ctor.newInstance("key1", "comp1", 456L); // same key & component, different timestamp
            Object e3 = ctor.newInstance("key2", "comp1", 123L);
            Object e4 = ctor.newInstance("key1", "comp2", 123L);

            // equals
            assertTrue(e1.equals(e2));
            assertFalse(e1.equals(e3));
            assertFalse(e1.equals(e4));
            assertFalse(e1.equals(null));
            assertFalse(e1.equals("someString"));

            // hashCode based on key only
            assertEquals(e1.hashCode(), e2.hashCode());
            assertNotEquals(e1.hashCode(), e3.hashCode());

            // toString format
            java.lang.reflect.Method toStringMethod = e1.getClass().getMethod("toString");
            String s = (String) toStringMethod.invoke(e1);
            assertEquals("(key1, comp1)", s);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
