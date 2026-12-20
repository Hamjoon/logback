package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    /** Helper to invoke protected methods via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) {
        try {
            Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testDefaultConstructorSetsDefaults() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // default max components = 64 (as set in constructor)
        assertEquals(64, tracker.getMaxComponents());

        // default buffer size = 256 (constant)
        assertEquals(256, tracker.getBufferSize());

        // timeout should be the library default (non‑zero)
        assertTrue(tracker.getTimeout() > 0);
    }

    @Test
    public void testSetAndGetBufferSize_affectsBuiltBuffers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // change the buffer size
        tracker.setBufferSize(42);
        assertEquals(42, tracker.getBufferSize());

        // create a component – the underlying CyclicBuffer must have the new size
        CyclicBuffer<String> buf = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertEquals(42, buf.getMaxSize());
    }

    @Test
    public void testProcessPriorToRemoval_clearsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> buf = tracker.getOrCreate("clearMe", System.currentTimeMillis());

        // fill the buffer with a few entries
        buf.add("a");
        buf.add("b");
        buf.add("c");
        assertEquals(3, buf.length());

        // invoke the protected processPriorToRemoval
        invokeProtected(tracker, "processPriorToRemoval",
                new Class[]{CyclicBuffer.class}, buf);

        // buffer must be empty now
        assertEquals(0, buf.length());
        assertTrue(buf.asList().isEmpty());
    }

    @Test
    public void testLiveKeysOrdering_preservesInsertionOrder() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertThat(liveKeys, contains("first", "second", "third"));
    }

    @Test
    public void testEndOfLife_movesKeyToLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        tracker.getOrCreate("temp", System.currentTimeMillis());
        assertThat(tracker.liveKeysAsOrderedList(), hasItem("temp"));
        assertThat(tracker.lingererKeysAsOrderedList(), not(hasItem("temp")));

        // move to lingerers
        tracker.endOfLife("temp");

        // now it should disappear from live keys and appear in lingerer keys
        assertThat(tracker.liveKeysAsOrderedList(), not(hasItem("temp")));
        assertThat(tracker.lingererKeysAsOrderedList(), contains("temp"));
    }

    @Test
    public void testRemoveStaleComponentsAfterTimeout() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // make timeout very short so we can force expiration
        tracker.setTimeout(10L); // 10 ms

        long creationTime = System.currentTimeMillis();
        tracker.getOrCreate("old", creationTime);
        tracker.endOfLife("old");

        // ensure it is in lingerers before removal
        assertThat(tracker.lingererKeysAsOrderedList(), contains("old"));

        // simulate passage of time – 20 ms later
        long later = creationTime + 20L;
        tracker.removeStaleComponents(later);

        // now the lingerer map must be empty and the key removed completely
        assertThat(tracker.lingererKeysAsOrderedList(), empty());
        assertThat(tracker.allKeys(), not(hasItem("old")));
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testIsComponentStale_isAlwaysFalse() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        CyclicBuffer<String> buf = tracker.getOrCreate("any", System.currentTimeMillis());

        // invoke protected method
        Boolean stale = (Boolean) invokeProtected(tracker, "isComponentStale",
                new Class[]{CyclicBuffer.class}, buf);
        assertFalse(stale);
    }

    @Test
    public void testMaxComponentsLimit_isEnforced() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2); // only keep two live components

        tracker.getOrCreate("one", System.currentTimeMillis());
        tracker.getOrCreate("two", System.currentTimeMillis());

        // both should be present
        assertThat(tracker.liveKeysAsOrderedList(), contains("one", "two"));

        // adding a third should evict the oldest ("one")
        tracker.getOrCreate("three", System.currentTimeMillis());

        List<String> live = tracker.liveKeysAsOrderedList();
        assertThat(live, hasSize(2));
        assertThat(live, not(hasItem("one")));
        assertThat(live, contains("two", "three"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrCreate_nullKey_throwsException() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate(null, System.currentTimeMillis());
    }

    @Test
    public void testAllKeysReflectsBothLiveAndLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        tracker.getOrCreate("liveKey", System.currentTimeMillis());
        tracker.getOrCreate("lingerKey", System.currentTimeMillis());
        tracker.endOfLife("lingerKey");

        // allKeys should contain both entries
        assertThat(tracker.allKeys(), containsInAnyOrder("liveKey", "lingerKey"));
    }

    @Test
    public void testAllComponentsReturnsOnlyLiveComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        CyclicBuffer<String> live = tracker.getOrCreate("live", System.currentTimeMillis());
        CyclicBuffer<String> linger = tracker.getOrCreate("linger", System.currentTimeMillis());
        tracker.endOfLife("linger");

        // allComponents should contain only the live buffer
        assertThat(tracker.allComponents(), contains(live));
        assertThat(tracker.allComponents(), not(hasItem(linger)));
    }

}
