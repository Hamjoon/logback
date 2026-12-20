package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_removeStaleComponents_Test {

    /**
     * Concrete tracker used in the tests.
     */
    private TestTracker tracker;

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
     * Concrete implementation {@link AbstractComponentTracker} for the
     * {@code TestComponent} type.  Staleness is driven by the {@code staleKeys}
     * set that the test can manipulate.
     */
    private static class TestTracker extends AbstractComponentTracker<TestComponent> {

        private final Set<String> staleKeys = new HashSet<>();

        /**
         * Allows the test to declare a key as stale or not stale.
         */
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
            // Staleness is decided solely by the key that the test registers.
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
        // Use the default lingering timeout; tests can override if needed.
        tracker.setTimeout(AbstractComponentTracker.LINGERING_TIMEOUT);
    }

    /**
     * Verify that a component marked as stale is removed from the main map
     * when {@code removeStaleComponents} is invoked.
     */
    @Test
    void removeStaleComponents_removesStaleFromLiveMap() {
        final String key = "staleKey";
        final long now = System.currentTimeMillis();
        // Create the component and mark it as stale.
        tracker.getOrCreate(key, now);
        tracker.setStale(key, true);
        // Force a removal iteration (now must be at least WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        // milliseconds after the internal lastCheck, which is initially 0).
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
        // Create the component and ensure it is not marked stale.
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
        // Create component and immediately mark it as end‑of‑life.
        tracker.getOrCreate(key, creationTime);
        tracker.endOfLife(key);
        // At this point the component should be in the lingerers map.
        assertEquals(1, tracker.getComponentCount(), "Component should be present after endOfLife");
        // Simulate a time far enough in the future to exceed the lingering timeout.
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
        // Populate with two components.
        tracker.getOrCreate("c1", 0);
        tracker.getOrCreate("c2", 0);
        assertEquals(2, tracker.getComponentCount());
        // First call – far enough in the future to perform a real removal.
        long firstNow = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 10;
        tracker.removeStaleComponents(firstNow);
        // Second call – only 5 ms later, which is less than the required interval.
        long secondNow = firstNow + 5;
        tracker.removeStaleComponents(secondNow);
        // Expect no change from the state after the first call.
        assertEquals(2, tracker.getComponentCount(), "Components should remain unchanged when removal is called too soon");
    }

    /**
     * Normal removal: a stale component should be moved to the lingerers map
     * while a non‑stale component stays in the live map.
     */
    @Test
    void normalRemovalMovesStaleToLingerers() {
        // Create a good component and a stale component.
        tracker.getOrCreate("good", 0);
        tracker.setStale("good", false);
        tracker.getOrCreate("stale", 0);
        tracker.setStale("stale", true);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // The live map should contain only "good".
        assertTrue(tracker.allKeys().contains("good"));
        assertFalse(tracker.allKeys().contains("stale"));
        // The lingerers map is internal; we verify via component count.
        // After moving to lingerers, the component is still counted, so count == 2.
        assertEquals(2, tracker.getComponentCount(), "Both components should still be counted (one in live, one in lingerers)");
    }

    /**
     * Verify that exceeding {@code maxComponents} evicts the eldest entry
     * according to access order.
     */
    @Test
    void exceedingMaxComponentsRemovesOldestEntries() {
        tracker.setMaxComponents(2);
        // Access order: c1 -> c2 -> c3
        tracker.getOrCreate("c1", 0);
        tracker.getOrCreate("c2", 0);
        tracker.getOrCreate("c3", 0);
        // Ensure all three are present before eviction.
        assertEquals(3, tracker.getComponentCount());
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // c1 should have been evicted.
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
        // "old" is stale, "new" is fresh.
        tracker.getOrCreate("old", 0);
        tracker.setStale("old", true);
        tracker.getOrCreate("new", 0);
        tracker.setStale("new", false);
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // Only "new" should remain in the live map.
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
        // Populate with a couple of components to trigger the eviction logic.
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
        // component that will cause exception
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
        // Tracker that throws for key "lingerBoom".
        ThrowingTracker throwingTracker = new ThrowingTracker("lingerBoom");
        throwingTracker.setTimeout(AbstractComponentTracker.LINGERING_TIMEOUT);
        throwingTracker.getOrCreate("lingerBoom", 0);
        // Mark as stale so that the first removal moves it to lingerers.
        throwingTracker.setStale("lingerBoom", true);
        // First removal moves the entry to lingerers (no exception yet because
        // isComponentStale is evaluated before the move).
        long firstNow = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        throwingTracker.removeStaleComponents(firstNow);
        // Second removal should evaluate the entry in lingerers and throw.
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
