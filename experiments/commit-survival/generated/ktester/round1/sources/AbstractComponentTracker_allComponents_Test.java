package ch.qos.logback.core.spi;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Tests for {@link AbstractComponentTracker#allComponents()}.
 */
@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_allComponents_Test {

    private StringComponentTracker tracker;

    /* package‑private fields are defined in {@link AbstractComponentTracker};
       they are accessed via reflection in the tests. */

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * for testing with {@code String} components.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of the test the component is simply the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No special processing required for the test.
        }
    }

    /**
     * Custom {@link LinkedHashMap} that can be instructed (by another thread) to throw a
     * {@link ConcurrentModificationException} during iteration. This is used to reliably
     * provoke the exception while {@code allComponents()} is iterating over the map.
     */
    private static class CmeInjectingLinkedHashMap<K, V> extends LinkedHashMap<K, V> {

        private static final long serialVersionUID = 1L;

        /**
         * When {@code true} the next call to {@code Iterator.next()} will throw the exception.
         */
        volatile boolean triggerException = false;

        @Override
        public Collection<V> values() {
            Collection<V> original = super.values();
            return new AbstractCollection<V>() {
                @Override
                public Iterator<V> iterator() {
                    Iterator<V> it = original.iterator();
                    return new Iterator<V>() {
                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public V next() {
                            if (triggerException) {
                                throw new ConcurrentModificationException(
                                        "Injected CME for test purposes");
                            }
                            return it.next();
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return original.size();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new StringComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure maps are cleared between tests in case a test mutates them.
        // Use reflection because the fields are package‑private.
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        liveMapField.setAccessible(true);
        lingerersMapField.setAccessible(true);
        ((Map<?, ?>) liveMapField.get(tracker)).clear();
        ((Map<?, ?>) lingerersMapField.get(tracker)).clear();
    }

    @Test
    void allComponents_ShouldReturnEmptyCollection_WhenNoComponentsAdded() {
        // Given: a freshly created tracker (no live or lingering components)
        // When
        Collection<String> result = tracker.allComponents();
        // Then
        assertNotNull(result, "Resulting collection must not be null");
        assertTrue(result.isEmpty(), "Result should be empty when no components are present");
    }

    @Test
    void allComponents_ShouldReturnLiveAndLingererComponents_InCorrectOrder() {
        // Given
        String liveKey1 = "live1";
        String liveKey2 = "live2";
        tracker.getOrCreate(liveKey1, System.currentTimeMillis());
        tracker.getOrCreate(liveKey2, System.currentTimeMillis());

        // Move one component to the lingerers map.
        tracker.endOfLife(liveKey1);

        // When
        Collection<String> all = tracker.allComponents();

        // Then
        assertNotNull(all, "Resulting collection must not be null");
        assertEquals(2, all.size(), "There should be exactly two components returned");

        // Verify ordering: live components first, then lingerers.
        List<String> asList = (List<String>) all;
        assertEquals(liveKey2, asList.get(0), "First element should be the live component");
        assertEquals(liveKey1, asList.get(1), "Second element should be the lingering component");
    }

    @Test
    void allComponents_ShouldThrowNPE_WhenLiveMapIsNull() throws Exception {
        // Given: force liveMap to null via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);

        // When / Then
        assertThrows(NullPointerException.class,
                () -> tracker.allComponents(),
                "Calling allComponents() with a null liveMap should throw NPE");
    }

    @Test
    void allComponents_ShouldThrowNPE_WhenLingerersMapIsNull() throws Exception {
        // Given: force lingerersMap to null via reflection
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        lingerersMapField.set(tracker, null);

        // When / Then
        assertThrows(NullPointerException.class,
                () -> tracker.allComponents(),
                "Calling allComponents() with a null lingerersMap should throw NPE");
    }

    @Test
    void allComponents_ShouldThrowCME_WhenLiveMapIsModifiedConcurrently() throws Exception {
        // Given: replace liveMap with a custom map that can inject CME
        CmeInjectingLinkedHashMap<String, Object> cmeMap = new CmeInjectingLinkedHashMap<>();

        // Populate the original liveMap via the public API.
        tracker.getOrCreate("comp1", System.currentTimeMillis());

        // Capture the original map before we replace it.
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> originalLiveMap = (Map<String, Object>) liveMapField.get(tracker);

        // Swap the internal map via reflection.
        liveMapField.set(tracker, cmeMap);
        // Copy the existing entry into the new map so that iteration has something to traverse.
        cmeMap.putAll(originalLiveMap);

        // Start a thread that will trigger the exception shortly after iteration begins.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> future = executor.submit(() -> {
            try {
                Thread.sleep(10);
                cmeMap.triggerException = true;
            } catch (InterruptedException ignored) {
            }
        });

        // When / Then
        assertThrows(ConcurrentModificationException.class,
                () -> tracker.allComponents(),
                "Concurrent modification of liveMap should cause CME");

        // ensure the helper thread finishes
        future.get();
        executor.shutdownNow();
    }

    @Test
    void allComponents_ShouldThrowCME_WhenLingerersMapIsModifiedConcurrently() throws Exception {
        // Given: populate liveMap normally and replace lingerersMap with a CME‑injecting map
        tracker.getOrCreate("liveA", System.currentTimeMillis());
        tracker.endOfLife("liveA");

        // Prepare the CME‑injecting map.
        CmeInjectingLinkedHashMap<String, Object> cmeLingerMap = new CmeInjectingLinkedHashMap<>();

        // Capture the original lingerers map before we replace it.
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> originalLingerMap = (Map<String, Object>) lingerersMapField.get(tracker);

        // Swap the internal lingerersMap via reflection.
        lingerersMapField.set(tracker, cmeLingerMap);
        // Copy existing entries into the new map.
        cmeLingerMap.putAll(originalLingerMap);

        // Thread that will trigger the exception while the iterator over lingerersMap runs.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> future = executor.submit(() -> {
            try {
                Thread.sleep(10);
                cmeLingerMap.triggerException = true;
            } catch (InterruptedException ignored) {
            }
        });

        // When / Then
        assertThrows(ConcurrentModificationException.class,
                () -> tracker.allComponents(),
                "Concurrent modification of lingerersMap should cause CME");

        // wait for helper thread
        future.get();
        executor.shutdownNow();
    }

    /* -----------------------------------------------------------------
       Helper assertions – we deliberately avoid static imports to keep the file
       self‑contained and compilable without additional configuration.
       ----------------------------------------------------------------- */
    private static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " Expected:<" + expected + "> but was:<" + actual + ">");
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable executable, String message) {
        try {
            executable.run();
        } catch (Throwable actualThrown) {
            if (expectedType.isInstance(actualThrown)) {
                return; // test passed
            }
            throw new AssertionError(message + " Expected exception of type " + expectedType.getName()
                    + " but got " + actualThrown.getClass().getName(), actualThrown);
        }
        throw new AssertionError(message + " Expected exception of type " + expectedType.getName() + " but no exception was thrown");
    }
}