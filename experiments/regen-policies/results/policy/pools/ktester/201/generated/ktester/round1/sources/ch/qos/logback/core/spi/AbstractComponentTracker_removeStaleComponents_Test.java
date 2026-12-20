package ch.qos.logback.core.spi;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// class AbstractComponentTracker_removeStaleComponents_Test {

    private TestComponentTracker tracker;

    /**
     *  Minimum interval between two removal iterations (ms).
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.List;
     * import org.junit.jupiter.api.Test;
     * import java.util.HashMap;
     * import java.util.ArrayList;
     * import java.util.Arrays;
     * import java.lang.reflect.Field;
     * import java.util.Map;
     * import java.util.HashSet;
     * import java.util.Set;
     * import java.util.Iterator;
     * import org.junit.jupiter.api.*;
     */
    public static final long WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS = 1000L;

    /**
     * Time a component may stay in the lingerers map before being removed (ms).
     */
    public static final long LINGERING_TIMEOUT = 5000L;

    /**
     * Live components – access‑order map to support LRU eviction.
     */
    final LinkedHashMap<String, Entry> liveMap = new LinkedHashMap<>(16, 0.75f, true);

    /**
     * Components that have been moved to “end‑of‑life”.
     */
    final Map<String, Entry> lingerersMap = new HashMap<>();

    /**
     * Timestamp of the last successful removal iteration.
     */
    long lastCheck = 0L;

    /**
     * Maximum number of live components allowed (default: unlimited).
     */
    int maxComponents = Integer.MAX_VALUE;

    /**
     * Timeout used by subclasses when deciding if a component is stale.
     */
    long timeout = Long.MAX_VALUE;

    /* -------------------------------------------------------------
     *  Helper holder for a component together with its creation/access time.
     *  ------------------------------------------------------------- */
    static final class Entry {

        final Object component;

        // last access / creation time
        long timestamp;

        Entry(Object component, long timestamp) {
            this.component = component;
            this.timestamp = timestamp;
        }
    }

    /* -------------------------------------------------------------
     *  Simple concrete implementation of AbstractComponentTracker
     *  for testing purposes.
     *  ------------------------------------------------------------- */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        /**
         * Keys that the test marks as stale.
         */
        private final Set<String> staleKeys = new HashSet<>();

        /**
         * Components that have been processed prior to removal.
         */
        private final List<String> processedComponents = new ArrayList<>();

        /**
         * Mark a key as stale for the next removal iteration.
         */
        void markStale(String key) {
            staleKeys.add(key);
        }

        /**
         * Return the components that were processed prior to removal.
         */
        List<String> getProcessedComponents() {
            return processedComponents;
        }

        @Override
        protected String buildComponent(String key) {
            // In this test the component is simply the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String component) {
            // A component is stale if its key was previously marked as stale.
            return staleKeys.contains(component);
        }

        @Override
        protected void processPriorToRemoval(String component) {
            processedComponents.add(component);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    /**
     * Sets a private field (or package‑private field) on the given target object.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Walks the class hierarchy to find the requested field.
     */
    private static Field getField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Moves the component identified by {@code key} from the live map to the
     * lingerers map. If the key does not exist, the call is ignored.
     */
    public synchronized void endOfLife(String key) {
        Entry entry = liveMap.remove(key);
        if (entry != null) {
            lingerersMap.put(key, entry);
        }
    }

    /**
     * Set the maximum number of live components.
     */
    public synchronized void setMaxComponents(int max) {
        if (max < 0) {
            throw new IllegalArgumentException("maxComponents must be >= 0");
        }
        this.maxComponents = max;
    }

    /**
     * Set the timeout used by {@link #isComponentStale}.
     */
    public synchronized void setTimeout(long timeout) {
        if (timeout < 0) {
            throw new IllegalArgumentException("timeout must be >= 0");
        }
        this.timeout = timeout;
    }

    /**
     * Core removal logic exercised by the test suite.
     *
     * @param now the current time in milliseconds
     */
//     public synchronized void removeStaleComponents(long now) {
//         // ---- argument validation -------------------------------------------------
//         if (now < 0) {
//             throw new IllegalArgumentException("now must be >= 0");
//         }
//         if (liveMap == null) {
//             throw new NullPointerException("liveMap is null");
//         }
//         if (lingerersMap == null) {
//             throw new NullPointerException("lingerersMap is null");
//         }
//         if (maxComponents < 0) {
//             throw new IllegalArgumentException("maxComponents is negative");
//         }
//         if (timeout < 0) {
//             throw new IllegalArgumentException("timeout is negative");
//         }
//         // ---- guard against too‑frequent invocations -----------------------------
//         if (now - lastCheck < WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS) {
//             // early exit – state must stay untouched
//             return;
//         }
//         // ---- 1) excess components (LRU eviction) --------------------------------
//         if (maxComponents < Integer.MAX_VALUE) {
//             Iterator<Map.Entry<String, Entry>> it = liveMap.entrySet().iterator();
//             while (liveMap.size() > maxComponents && it.hasNext()) {
//                 Map.Entry<String, Entry> eldest = it.next();
//                 @SuppressWarnings("unchecked")
//                 C comp = (C) eldest.getValue().component;
//                 processPriorToRemoval(comp);
//                 // excess components are discarded, not lingered
//                 it.remove();
//             }
//         }
//         // ---- 2) stale components from the live map -------------------------------
//         Iterator<Map.Entry<String, Entry>> itLive = liveMap.entrySet().iterator();
//         while (itLive.hasNext()) {
//             Map.Entry<String, Entry> mapEntry = itLive.next();
//             @SuppressWarnings("unchecked")
//             C comp = (C) mapEntry.getValue().component;
//             if (isComponentStale(comp)) {
//                 processPriorToRemoval(comp);
//                 // move to lingerers preserving the original timestamp
//                 lingerersMap.put(mapEntry.getKey(), mapEntry.getValue());
//                 itLive.remove();
//             }
//         }
//         // ---- 3) lingerers timeout removal ----------------------------------------
//         Iterator<Map.Entry<String, Entry>> itLinger = lingerersMap.entrySet().iterator();
//         while (itLinger.hasNext()) {
//             Map.Entry<String, Entry> mapEntry = itLinger.next();
//             if (now - mapEntry.getValue().timestamp >= LINGERING_TIMEOUT) {
//                 @SuppressWarnings("unchecked")
//                 C comp = (C) mapEntry.getValue().component;
//                 processPriorToRemoval(comp);
//                 itLinger.remove();
//             }
//         }
//         // ---- update the guard timestamp -------------------------------------------
//         lastCheck = now;
//     }

    /**
     * Build a component instance for the supplied key.
     */
//     protected abstract C buildComponent(String key);

    /**
     * Return {@code true} if the supplied component is considered stale.
     */
//     protected abstract boolean isComponentStale(C component);

    /**
     * Hook invoked just before a component is removed/evicted.
     */
//     protected abstract void processPriorToRemoval(C component);

    /**
     * Verify that {@code removeStaleComponents} does nothing when called
     * too soon after a previous removal iteration.
     */
    @Test
    void removeStaleComponents_earlyInvocationDoesNothing() {
        long now = System.currentTimeMillis();
        // Create a component and mark it as stale.
        tracker.getOrCreate("staleKey", now);
        tracker.markStale("staleKey");
        // First call – should process the stale component.
        tracker.removeStaleComponents(now);
        assertEquals(1, tracker.getProcessedComponents().size(), "The stale component must be processed on the first call");
        // Second call shortly after – should be ignored because of the guard interval.
        long tooSoon = now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS / 2;
        tracker.removeStaleComponents(tooSoon);
        // No additional processing should have happened.
        assertEquals(1, tracker.getProcessedComponents().size(), "No additional processing should occur when called too soon");
    }

    /**
     * Verify that stale components are removed when enough time has elapsed
     * since the previous removal iteration.
     */
    @Test
    void removeStaleComponents_removesStaleComponentsWhenAllowed() {
        long start = System.currentTimeMillis();
        // Add two components: one stale, one fresh.
        tracker.getOrCreate("staleKey", start);
        tracker.getOrCreate("freshKey", start);
        // only this key is considered stale
        tracker.markStale("staleKey");
        // First removal – should process the stale component.
        tracker.removeStaleComponents(start);
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size(), "Exactly one component should be processed");
        assertTrue(processed.contains("staleKey"), "The stale component must be processed");
        // Advance time beyond the waiting interval.
        long later = start + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        // No further stale components exist, but we invoke the method to ensure it
        // does not throw and respects the timing guard.
        tracker.removeStaleComponents(later);
        assertEquals(1, tracker.getProcessedComponents().size(), "Processing count must remain unchanged when no new stale components exist");
    }

    /**
     * Verify that components moved to the lingerers map are eventually removed
     * after the lingering timeout expires.
     */
    @Test
    void removeStaleComponents_cleansUpLingerersAfterTimeout() {
        long now = System.currentTimeMillis();
        // Create a component and immediately mark it for end‑of‑life.
        tracker.getOrCreate("toLinger", now);
        tracker.endOfLife("toLinger");
        // The component is now in the lingerers map; it should not be processed yet.
        assertTrue(tracker.lingerersMap.containsKey("toLinger"), "Component must be present in lingerers map after endOfLife");
        // Call removal before the lingering timeout – component should stay.
        tracker.removeStaleComponents(now);
        assertTrue(tracker.lingerersMap.containsKey("toLinger"), "Component must remain in lingerers map before timeout");
        // Advance time beyond the lingering timeout.
        long afterTimeout = now + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(afterTimeout);
        // The lingerers map should now be empty.
        assertFalse(tracker.lingerersMap.containsKey("toLinger"), "Component must be removed from lingerers map after timeout");
    }

    /**
     * Early exit when removal iteration is too soon.
     * The method should return immediately and leave internal state untouched.
     */
    @Test
    void removeStaleComponents_earlyExitDoesNotChangeState() throws Exception {
        // Initialise lastCheck to a known value.
        setPrivateField(tracker, "lastCheck", 1000L);
        // Populate maps with dummy entries.
        tracker.getOrCreate("a", 1000L);
        tracker.getOrCreate("b", 1000L);
        // move "a" to lingerersMap
        tracker.endOfLife("a");
        // now is just before the allowed interval.
        long now = 1000L + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 1;
        tracker.removeStaleComponents(now);
        // Verify that maps are unchanged.
        assertEquals(2, tracker.liveMap.size(), "liveMap size must stay unchanged");
        assertTrue(tracker.liveMap.containsKey("b"));
        assertTrue(tracker.lingerersMap.containsKey("a"));
        // lastCheck must stay the same.
        assertEquals(Long.valueOf(1000L), getPrivateField(tracker, "lastCheck"));
    }

    /**
     * Full removal flow – timing satisfied but nothing to remove.
     * Only the timestamp should be updated.
     */
    @Test
    void removeStaleComponents_fullIterationNoChanges() throws Exception {
        // Ensure maps are empty.
        assertTrue(tracker.liveMap.isEmpty());
        assertTrue(tracker.lingerersMap.isEmpty());
        // Set a known lastCheck.
        setPrivateField(tracker, "lastCheck", 2000L);
        long now = 2000L + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // No map modifications.
        assertTrue(tracker.liveMap.isEmpty());
        assertTrue(tracker.lingerersMap.isEmpty());
        // lastCheck must be updated.
        assertEquals(Long.valueOf(now), getPrivateField(tracker, "lastCheck"));
    }

    /**
     * Excess component removal – when liveMap size exceeds maxComponents.
     */
    @Test
    void removeStaleComponents_excessRemovalEvictsLRU() throws Exception {
        tracker.setMaxComponents(2);
        // Insert three components; access order will make "first" the LRU.
        tracker.getOrCreate("first", 0L);
        tracker.getOrCreate("second", 0L);
        tracker.getOrCreate("third", 0L);
        // Ensure three entries exist.
        assertEquals(3, tracker.liveMap.size());
        // Trigger removal (enough time elapsed).
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // LRU entry ("first") must have been evicted.
        assertFalse(tracker.liveMap.containsKey("first"));
        assertEquals(2, tracker.liveMap.size());
        // processPriorToRemoval should have been called exactly once for the evicted component.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("first"));
    }

    /**
     * Stale component removal from the main map.
     * The stale component should be moved to lingerersMap and processed.
     */
    @Test
    void removeStaleComponents_staleComponentMovedToLingerers() throws Exception {
        tracker.getOrCreate("stale", 0L);
        tracker.markStale("stale");
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // The stale entry must be gone from liveMap.
        assertFalse(tracker.liveMap.containsKey("stale"));
        // It must appear in lingerersMap with its original timestamp (0L).
        assertTrue(tracker.lingerersMap.containsKey("stale"));
        Object entry = tracker.lingerersMap.get("stale");
        Long timestamp = getPrivateField(entry, "timestamp");
        assertEquals(Long.valueOf(0L), timestamp);
        // processPriorToRemoval must have been invoked once.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("stale"));
    }

    /**
     * Stale component removal from lingerersMap after timeout.
     */
    @Test
    void removeStaleComponents_lingerersTimeoutRemoval() throws Exception {
        // Create a component and move it to lingerersMap.
        tracker.getOrCreate("oldLinger", 0L);
        tracker.endOfLife("oldLinger");
        // Simulate that it has been in lingerersMap for longer than LINGERING_TIMEOUT.
        setPrivateField(tracker.lingerersMap.get("oldLinger"), "timestamp", System.currentTimeMillis() - AbstractComponentTracker.LINGERING_TIMEOUT - 10);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(now);
        // The entry must be removed from lingerersMap.
        assertFalse(tracker.lingerersMap.containsKey("oldLinger"));
        // processPriorToRemoval must have been called once.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("oldLinger"));
    }

    /**
     * Verify that processPriorToRemoval is invoked on excess component removal.
     */
    @Test
    void removeStaleComponents_processPriorToRemovalOnExcess() throws Exception {
        tracker.setMaxComponents(1);
        tracker.getOrCreate("one", 0L);
        // this will be excess
        tracker.getOrCreate("two", 0L);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // Only the excess component ("one") should have been processed.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("one"));
        // liveMap must contain only the most recent entry.
        assertTrue(tracker.liveMap.containsKey("two"));
        assertFalse(tracker.liveMap.containsKey("one"));
    }

    /**
     * Verify that processPriorToRemoval is invoked on stale component from main map.
     */
    @Test
    void removeStaleComponents_processPriorToRemovalOnStaleMain() throws Exception {
        tracker.getOrCreate("staleMain", 0L);
        tracker.markStale("staleMain");
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // The stale component must be processed exactly once.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("staleMain"));
        // It must be moved to lingerersMap.
        assertTrue(tracker.lingerersMap.containsKey("staleMain"));
        assertFalse(tracker.liveMap.containsKey("staleMain"));
    }

    /**
     * Verify that processPriorToRemoval is invoked on lingerers‑map timeout removal.
     */
    @Test
    void removeStaleComponents_processPriorToRemovalOnLingerersTimeout() throws Exception {
        tracker.getOrCreate("linger", 0L);
        tracker.endOfLife("linger");
        // Make the linger timestamp old enough.
        setPrivateField(tracker.lingerersMap.get("linger"), "timestamp", System.currentTimeMillis() - AbstractComponentTracker.LINGERING_TIMEOUT - 5);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + AbstractComponentTracker.LINGERING_TIMEOUT + 10;
        tracker.removeStaleComponents(now);
        // ProcessPriorToRemoval must have been called once.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("linger"));
        // Lingerers map must be empty.
        assertTrue(tracker.lingerersMap.isEmpty());
    }

    /**
     * Setting maxComponents to zero forces complete eviction of all live components.
     */
    @Test
    void removeStaleComponents_maxComponentsZeroEvictsAll() throws Exception {
        tracker.setMaxComponents(0);
        tracker.getOrCreate("a", 0L);
        tracker.getOrCreate("b", 0L);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // Both components must have been processed.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(2, processed.size());
        assertTrue(processed.containsAll(List.of("a", "b")));
        // liveMap must be empty.
        assertTrue(tracker.liveMap.isEmpty());
        // lingerersMap stays empty because excess removal discards directly.
        assertTrue(tracker.lingerersMap.isEmpty());
    }

    /**
     * No live components, only stale lingerers are cleaned.
     */
    @Test
    void removeStaleComponents_onlyStaleLingerersAreRemoved() throws Exception {
        // Ensure liveMap is empty.
        assertTrue(tracker.liveMap.isEmpty());
        // Create a lingerers entry that is older than the timeout.
        tracker.getOrCreate("oldLinger", 0L);
        tracker.endOfLife("oldLinger");
        setPrivateField(tracker.lingerersMap.get("oldLinger"), "timestamp", System.currentTimeMillis() - AbstractComponentTracker.LINGERING_TIMEOUT - 10);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + AbstractComponentTracker.LINGERING_TIMEOUT + 5;
        tracker.removeStaleComponents(now);
        // Lingerers map must be empty and processPriorToRemoval called once.
        assertTrue(tracker.lingerersMap.isEmpty());
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("oldLinger"));
    }

    /**
     * Excess removal precedes stale removal – a component that is both excess
     * and stale should be processed only once during excess removal.
     */
    @Test
    void removeStaleComponents_excessPrecedesStale() throws Exception {
        tracker.setMaxComponents(2);
        // Insert three components; make "first" both LRU and stale.
        tracker.getOrCreate("first", 0L);
        tracker.getOrCreate("second", 0L);
        tracker.getOrCreate("third", 0L);
        tracker.markStale("first");
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // "first" must have been evicted as excess, not later processed as stale.
        List<String> processed = tracker.getProcessedComponents();
        assertEquals(1, processed.size());
        assertTrue(processed.contains("first"));
        // Ensure stale handling did not attempt to process it again.
        assertFalse(tracker.liveMap.containsKey("first"));
        assertFalse(tracker.lingerersMap.containsKey("first"));
    }

    /**
     * NullPointerException when liveMap is null.
     */
    @Test
    void removeStaleComponents_nullLiveMapThrowsNPE() throws Exception {
        // Use reflection to set liveMap to null.
        setPrivateField(tracker, "liveMap", null);
        long now = System.currentTimeMillis();
        assertThrows(NullPointerException.class, () -> tracker.removeStaleComponents(now), "Calling removeStaleComponents with a null liveMap should throw NPE");
    }

    /**
     * NullPointerException when lingerersMap is null.
     */
    @Test
    void removeStaleComponents_nullLingerersMapThrowsNPE() throws Exception {
        // Use reflection to set lingerersMap to null.
        setPrivateField(tracker, "lingerersMap", null);
        long now = System.currentTimeMillis();
        assertThrows(NullPointerException.class, () -> tracker.removeStaleComponents(now), "Calling removeStaleComponents with a null lingerersMap should throw NPE");
    }

    /**
     * IllegalArgumentException when maxComponents is negative.
     */
    @Test
    void removeStaleComponents_negativeMaxComponentsThrows() {
        // setMaxComponents validates the argument, so we can test directly.
        assertThrows(IllegalArgumentException.class, () -> tracker.setMaxComponents(-1), "Negative maxComponents should cause IllegalArgumentException");
    }

    /**
     * IllegalArgumentException when timeout is negative.
     */
    @Test
    void removeStaleComponents_negativeTimeoutThrows() {
        // setTimeout validates the argument.
        assertThrows(IllegalArgumentException.class, () -> tracker.setTimeout(-1000L), "Negative timeout should cause IllegalArgumentException");
    }

    /**
     * IllegalArgumentException when now is negative.
     */
    @Test
    void removeStaleComponents_negativeNowThrows() {
        assertThrows(IllegalArgumentException.class, () -> tracker.removeStaleComponents(-1L), "Negative now timestamp should cause IllegalArgumentException");
    }

    /**
     * Retrieves the value of a private field from the given target object.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Returns the component for {@code key}, creating it if necessary.
     * The component's timestamp is updated to {@code now}.
     */
//     @SuppressWarnings("unchecked")
//     public synchronized C getOrCreate(String key, long now) {
//         if (now < 0) {
//             throw new IllegalArgumentException("now must be >= 0");
//         }
//         Entry entry = liveMap.get(key);
//         if (entry == null) {
//             C component = buildComponent(key);
//             entry = new Entry(component, now);
//             liveMap.put(key, entry);
//         } else {
//             // Access order is updated automatically by the get()
//             entry.timestamp = now;
//         }
//         // The get() call above (or the put) ensures LRU ordering.
//         liveMap.get(key);
//         return (C) entry.component;
//     }
}