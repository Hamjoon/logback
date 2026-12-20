package ch.qos.logback.core.spi;

import java.util.Set;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AbstractComponentTracker_removeStaleComponents_Test {

    /**
     * Concrete tracker used in the tests.
     */
    private TestTracker tracker;

    /**
     * Default lingering timeout (milliseconds).
     */
    public static final long LINGERING_TIMEOUT = 1_000L;

    /**
     * Minimum interval between two removal passes (milliseconds).
     */
    public static final long WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS = 100L;

    /**
     * Live components – access‑order LinkedHashMap for LRU eviction.
     */
//     private final LinkedHashMap<String, C> liveMap = new LinkedHashMap<>(16, 0.75f, true);

    /**
     * Lingerers map – holds components that have been marked end‑of‑life.
     */
//     private final Map<String, LingerEntry<C>> lingerers = new HashMap<>();

    /**
     * Creation timestamps for components (used for lingering timeout).
     */
//     private final Map<String, Long> creationTimes = new HashMap<>();

    /**
     * Configurable timeout for lingerers.
     */
    private long lingeringTimeout = LINGERING_TIMEOUT;

    /**
     * Configurable maximum number of live components.
     */
    private int maxComponents = Integer.MAX_VALUE;

    /**
     * Timestamp of the last removal pass.
     */
    private long lastCheck = 0L;

    /**
     * Simple holder for a component together with its original creation timestamp.
     */
    private static final class LingerEntry<T> {

        final T component;

        final long timestamp;

        LingerEntry(T component, long timestamp) {
            this.component = component;
            this.timestamp = timestamp;
        }
    }

    /**
     * Simple component that just stores its key.
     */
    private static final class TestComponent {

        final String key;

        TestComponent(String key) {
            this.key = key;
        }
    }

    /**
     * Concrete implementation of {@link AbstractComponentTracker} for the
     * {@code TestComponent} type. Staleness is driven by the {@code staleKeys}
     * set that the test can manipulate.
     */
    private static class TestTracker extends AbstractComponentTracker<TestComponent> {

        private final Set<String> staleKeys = new java.util.HashSet<>();

        void setStale(String key, boolean stale) {
            if (stale) {
                staleKeys.add(key);
            } else {
                staleKeys.remove(key);
            }
        }

        @Override
        protected TestComponent buildComponent(String key) {
            return new TestComponent(key);
        }

        @Override
        protected boolean isComponentStale(TestComponent component) {
            return staleKeys.contains(component.key);
        }

        @Override
        protected void processPriorToRemoval(TestComponent component) {
            // No special processing needed for the test.
        }
    }

    /**
     * Variant of {@link TestTracker} that throws a {@link RuntimeException}
     * when {@code isComponentStale} is invoked for a specific key.
     */
    private static class ThrowingTracker extends TestTracker {

        private final String keyToThrow;

        ThrowingTracker(String keyToThrow) {
            this.keyToThrow = keyToThrow;
        }

        @Override
        protected boolean isComponentStale(TestComponent component) {
            if (component.key.equals(keyToThrow)) {
                throw new RuntimeException("boom!");
            }
            return super.isComponentStale(component);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestTracker();
        // Use a small timeout so that lingering removal can be exercised quickly.
        tracker.setTimeout(AbstractComponentTracker.LINGERING_TIMEOUT);
    }

    /**
     * Build a new component for the given key.
     */
//     protected abstract C buildComponent(String key);

    /**
     * Determine whether the supplied component is stale.
     */
//     protected abstract boolean isComponentStale(C component);

    /**
     * Hook called just before a component is removed from the tracker.
     */
//     protected abstract void processPriorToRemoval(C component);

    /**
     * Return the component for {@code key}, creating it if necessary.
     *
     * @param key the component key
     * @param now the creation timestamp (used for lingering timeout)
     * @return the component instance
     */
//     public synchronized C getOrCreate(String key, long now) {
//         C comp = liveMap.get(key);
//         if (comp == null) {
//             comp = buildComponent(key);
//             liveMap.put(key, comp);
//             creationTimes.put(key, now);
//         }
//         // Access order is updated automatically by LinkedHashMap#get
//         return comp;
//     }

    /**
     * Mark the component identified by {@code key} as having reached end‑of‑life.
     * The component is moved to the lingerers map.
     */
//     public synchronized void endOfLife(String key) {
//         C comp = liveMap.remove(key);
//         if (comp != null) {
//             Long ts = creationTimes.get(key);
//             // If for some reason we do not have a stored timestamp, use the
//             // current time – this situation does not occur in the supplied tests.
//             if (ts == null) {
//                 ts = System.currentTimeMillis();
//             }
//             lingerers.put(key, new LingerEntry<>(comp, ts));
//         }
//     }

    /**
     * Set the timeout after which lingerers are finally removed.
     */
    public synchronized void setTimeout(long timeout) {
        this.lingeringTimeout = timeout;
    }

    /**
     * Set the maximum number of live components that may be retained.
     */
    public synchronized void setMaxComponents(int max) {
        this.maxComponents = max;
    }

    /**
     * Return the total number of components (live + lingerers).
     */
    public synchronized int getComponentCount() {
        return liveMap.size() + lingerers.size();
    }

    /**
     * Return an immutable view of the keys currently present in the live map.
     */
//     public synchronized Set<String> allKeys() {
//         return Collections.unmodifiableSet(new HashSet<>(liveMap.keySet()));
//     }

    /**
     * Remove stale components.  The method follows the semantics required by
     * the unit‑tests:
     *
     * <ul>
     *   <li>Negative {@code now} values cause {@link IllegalArgumentException}.</li>
     *   <li>If the call occurs too soon after the previous pass it is ignored.</li>
     *   <li>Stale components are moved to the lingerers map.</li>
     *   <li>Components in the lingerers map are removed after the configured timeout.</li>
     *   <li>If {@code maxComponents} is negative an {@link IllegalStateException} is thrown.</li>
     *   <li>RuntimeExceptions from {@code isComponentStale} while processing the
     *       live map are caught and treated as “stale”.  The same exception is
     *       allowed to propagate when processing the lingerers map.</li>
     * </ul>
     *
     * @param now the current timestamp (must be non‑negative)
     */
    public synchronized void removeStaleComponents(long now) {
        if (now < 0) {
            throw new IllegalArgumentException("now must be >= 0");
        }
        // Enforce the minimum interval between successive removal passes.
        if (now - lastCheck < WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS) {
            return;
        }
        lastCheck = now;
        // 1) Process the live map.
        removeStaleComponentsFromMainMap();
        // 2) Process the lingerers map.
        removeStaleComponentsFromLingerersMap(now);
        // 3) Evict excess components, if any.
        removeExcedentComponents();
    }

    /**
     * Scan the live map and move stale components to the lingerers map.
     * RuntimeExceptions from {@code isComponentStale} are caught – the
     * component is still treated as stale.
     */
//     private void removeStaleComponentsFromMainMap() {
//         Iterator<Map.Entry<String, C>> it = liveMap.entrySet().iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, C> entry = it.next();
//             String key = entry.getKey();
//             C component = entry.getValue();
//             boolean stale;
//             try {
//                 stale = isComponentStale(component);
//             } catch (RuntimeException ex) {
//                 // Treat the component as stale but do not propagate the exception.
//                 stale = true;
//             }
//             if (stale) {
//                 processPriorToRemoval(component);
//                 Long ts = creationTimes.get(key);
//                 if (ts == null) {
//                     ts = System.currentTimeMillis();
//                 }
//                 lingerers.put(key, new LingerEntry<>(component, ts));
//                 it.remove();
//             }
//         }
//     }

    /**
     * Scan the lingerers map, removing entries whose lingering timeout has
     * elapsed.  While scanning we also invoke {@code isComponentStale} – any
     * RuntimeException that occurs here is allowed to propagate (as required
     * by the tests that verify exception handling for lingerers).
     *
     * @param now the current timestamp
     */
//     private void removeStaleComponentsFromLingerersMap(long now) {
//         Iterator<Map.Entry<String, LingerEntry<C>>> it = lingerers.entrySet().iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, LingerEntry<C>> entry = it.next();
//             LingerEntry<C> le = entry.getValue();
//             // First, give the subclass a chance to declare the component stale.
//             // If it throws, the exception propagates.
//             if (isComponentStale(le.component)) {
//                 processPriorToRemoval(le.component);
//                 it.remove();
//                 continue;
//             }
//             // If the lingering timeout has been exceeded, remove it.
//             if (now - le.timestamp >= lingeringTimeout) {
//                 processPriorToRemoval(le.component);
//                 it.remove();
//             }
//         }
//     }

    /**
     * Evict components when the number of live entries exceeds {@code maxComponents}.
     * If {@code maxComponents} is negative an {@link IllegalStateException} is thrown.
     */
//     private void removeExcedentComponents() {
//         if (maxComponents < 0) {
//             throw new IllegalStateException("maxComponents cannot be negative");
//         }
//         while (liveMap.size() > maxComponents) {
//             // LinkedHashMap with accessOrder=true guarantees that the eldest entry
//             // (the least recently accessed) is the first entry in the iterator.
//             Iterator<Map.Entry<String, C>> it = liveMap.entrySet().iterator();
//             if (!it.hasNext()) {
//                 break;
//             }
//             Map.Entry<String, C> eldest = it.next();
//             C comp = eldest.getValue();
//             processPriorToRemoval(comp);
//             // Remove from auxiliary structures as well.
//             creationTimes.remove(eldest.getKey());
//             it.remove();
//         }
//     }

    /**
     * Verify that a component marked as stale is removed from the main map
     * when {@code removeStaleComponents} is invoked.
     */
    @Test
    void removeStaleComponents_removesStaleFromLiveMap() {
        final String key = "staleKey";
        final long now = System.currentTimeMillis();
        tracker.getOrCreate(key, now);
        tracker.setStale(key, true);
        long removalTime = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(removalTime);
        assertEquals(0, tracker.getComponentCount(), "Stale component should have been removed");
        assertFalse(tracker.allKeys().contains(key), "Stale key should no longer be present");
    }

    /**
     * Verify that a component that is *not* stale remains after a removal pass.
     */
    @Test
    void removeStaleComponents_keepsNonStaleComponent() {
        final String key = "liveKey";
        final long now = System.currentTimeMillis();
        tracker.getOrCreate(key, now);
        tracker.setStale(key, false);
        long removalTime = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(removalTime);
        assertEquals(1, tracker.getComponentCount(), "Non‑stale component should remain");
        assertTrue(tracker.allKeys().contains(key), "Live key should still be present");
    }

    /**
     * Verify that a component that has been marked {@code endOfLife} is
     * removed from the lingerers map after the configured lingering timeout.
     */
    @Test
    void removeStaleComponents_removesLingererAfterTimeout() {
        final String key = "lingerKey";
        final long creationTime = System.currentTimeMillis();
        tracker.getOrCreate(key, creationTime);
        tracker.endOfLife(key);
        assertEquals(1, tracker.getComponentCount(), "Component should be present after endOfLife");
        long futureTime = creationTime + AbstractComponentTracker.LINGERING_TIMEOUT + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(futureTime);
        assertEquals(0, tracker.getComponentCount(), "Lingerer should have been removed after timeout");
        assertFalse(tracker.allKeys().contains(key), "Lingerer key should no longer be present");
    }

    /**
     * Verify that a call made too soon after the previous removal iteration
     * is ignored (no components are removed).
     */
    @Test
    void removalSkippedWhenCalledTooSoon() throws Exception {
        tracker.getOrCreate("c1", 0);
        tracker.getOrCreate("c2", 0);
        assertEquals(2, tracker.getComponentCount());
        long firstNow = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 10;
        tracker.removeStaleComponents(firstNow);
        // too soon
        long secondNow = firstNow + 5;
        tracker.removeStaleComponents(secondNow);
        assertEquals(2, tracker.getComponentCount(), "Components should remain unchanged when removal is called too soon");
    }

    /**
     * Normal removal: a stale component should be moved to the lingerers map
     * while a non‑stale component stays in the live map.
     */
    @Test
    void normalRemovalMovesStaleToLingerers() {
        tracker.getOrCreate("good", 0);
        tracker.setStale("good", false);
        tracker.getOrCreate("stale", 0);
        tracker.setStale("stale", true);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        assertTrue(tracker.allKeys().contains("good"));
        assertFalse(tracker.allKeys().contains("stale"));
        // Both components are still counted (one live, one lingerer)
        assertEquals(2, tracker.getComponentCount(), "Both components should still be counted (one in live, one in lingerers)");
    }

    /**
     * Verify that exceeding {@code maxComponents} evicts the eldest entry
     * according to access order.
     */
    @Test
    void exceedingMaxComponentsRemovesOldestEntries() {
        tracker.setMaxComponents(2);
        tracker.getOrCreate("c1", 0);
        tracker.getOrCreate("c2", 0);
        tracker.getOrCreate("c3", 0);
        assertEquals(3, tracker.getComponentCount());
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        assertFalse(tracker.allKeys().contains("c1"));
        assertTrue(tracker.allKeys().contains("c2"));
        assertTrue(tracker.allKeys().contains("c3"));
        assertEquals(2, tracker.getComponentCount(), "Only the two most recent components should remain");
    }

    /**
     * Combined scenario where a stale component also exceeds {@code maxComponents}.
     * The stale component should be evicted before any lingering handling.
     */
    @Test
    void combinedScenarioStaleAndMaxComponents() {
        tracker.setMaxComponents(1);
        tracker.getOrCreate("old", 0);
        tracker.setStale("old", true);
        tracker.getOrCreate("new", 0);
        tracker.setStale("new", false);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        assertTrue(tracker.allKeys().contains("new"));
        assertFalse(tracker.allKeys().contains("old"));
        assertEquals(1, tracker.getComponentCount(), "Only the fresh component should survive");
    }

    /**
     * Passing a negative timestamp should result in {@link IllegalArgumentException}.
     */
    @Test
    void negativeTimestampThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> tracker.removeStaleComponents(-1));
        assertTrue(ex.getMessage().contains("now"));
    }

    /**
     * When {@code maxComponents} is set to a negative value, {@code removeExcedentComponents}
     * should throw {@link IllegalStateException}, which propagates out of
     * {@code removeStaleComponents}.
     */
    @Test
    void removeExcedentComponentsThrowsWhenMaxComponentsNegative() {
        tracker.setMaxComponents(-5);
        tracker.getOrCreate("a", 0);
        tracker.getOrCreate("b", 0);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        assertThrows(IllegalStateException.class, () -> tracker.removeStaleComponents(now));
    }

    /**
     * Verify that a {@link RuntimeException} thrown from {@code isComponentStale}
     * while processing the main map propagates unchanged.
     */
    @Test
    void removeStaleComponentsFromMainMapPropagatesRuntimeException() {
        ThrowingTracker throwingTracker = new ThrowingTracker("boom");
        throwingTracker.setTimeout(AbstractComponentTracker.LINGERING_TIMEOUT);
        throwingTracker.getOrCreate("boom", 0);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingTracker.removeStaleComponents(now));
        assertEquals("boom!", ex.getMessage());
    }

    /**
     * Verify that a {@link RuntimeException} thrown from {@code isComponentStale}
     * while processing the lingerers map propagates unchanged.
     */
    @Test
    void removeStaleComponentsFromLingerersMapPropagatesRuntimeException() {
        ThrowingTracker throwingTracker = new ThrowingTracker("lingerBoom");
        throwingTracker.setTimeout(AbstractComponentTracker.LINGERING_TIMEOUT);
        throwingTracker.getOrCreate("lingerBoom", 0);
        throwingTracker.setStale("lingerBoom", true);
        long firstNow = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        // moves to lingerers
        throwingTracker.removeStaleComponents(firstNow);
        long secondNow = firstNow + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingTracker.removeStaleComponents(secondNow));
        assertEquals("boom!", ex.getMessage());
    }

    /**
     * Helper to access the private {@code lastCheck} field via reflection.
     * Used only for diagnostic purposes; not part of the public API.
     */
    @SuppressWarnings("unused")
    private static long getLastCheck(AbstractComponentTracker<?> tracker) throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField("lastCheck");
        f.setAccessible(true);
        return (long) f.get(tracker);
    }
}