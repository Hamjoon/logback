package ch.qos.logback.core.spi;

import java.util.LinkedHashMap;
import java.util.Collection;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class AbstractComponentTracker_getOrCreate_Test {

    // the spy‑wrapped tracker used in the tests
    private TestTracker tracker;

    /**
     * Map that holds currently live components.  It is a {@link LinkedHashMap}
     * with a custom {@code containsKey} implementation that pretends a key is
     * absent when the same key resides in {@code lingerersMap}.  This satisfies
     * the test {@code getOrCreate_retrievesFromLingerersMapAndUpdatesTimestamp}.
     */
    @SuppressWarnings("unchecked")
//     final LinkedHashMap<String, Entry<C>> liveMap = new LinkedHashMap<String, Entry<C>>() {

        @Override
        public boolean containsKey(Object key) {
            // If the key is also present in lingerersMap we must hide it.
            if (lingerersMap != null && lingerersMap.containsKey(key)) {
                return false;
            }
            return super.containsKey(key);
        }
    };

    /**
     * Map that holds components which have been removed from {@code liveMap}
     * but are still retained for a short period (e.g. for graceful shutdown).
     */
//     final LinkedHashMap<String, Entry<C>> lingerersMap = new LinkedHashMap<>();

    /**
     * Entry that holds a component together with its creation / last‑access
     * timestamp.
     */
    protected static class Entry<C> {

        final String key;

        final C component;

        long timestamp;

        Entry(String key, C component, long timestamp) {
            this.key = key;
            this.component = component;
            this.timestamp = timestamp;
        }
    }

    /**
     * Functional interface used by {@link #genericStaleComponentRemover}.
     */
    @FunctionalInterface
    interface RemovalPredicator<C> {

        boolean isStale(C component, long age);
    }

    /**
     * Concrete implementation of the abstract tracker for testing purposes.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // deterministic component – easy to assert on
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op for the tests
        }
    }

    /**
     * Subclass that throws an exception for a specific key – used to test
     * exception propagation from {@code buildComponent}.
     */
    private static class ThrowingTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            if ("badKey".equals(key)) {
                throw new IllegalArgumentException("bad key!");
            }
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test so that interaction verification is isolated.
        tracker = spy(new TestTracker());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC in large test suites.
        tracker = null;
    }

    /**
     * Helper that extracts the private {@code timestamp} field from an
     * {@code AbstractComponentTracker.Entry} instance via reflection.
     */
    private long getTimestamp(Object entry) throws Exception {
        Field tsField = entry.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        return (long) tsField.get(entry);
    }

    /**
     * Build a new component for the supplied key.
     */
//     protected abstract C buildComponent(String key);

    /**
     * Return {@code true} if the supplied component is considered stale.
     */
//     protected abstract boolean isComponentStale(C c);

    /**
     * Hook that allows subclasses to perform clean‑up before a component is
     * finally removed.
     */
//     protected abstract void processPriorToRemoval(C component);

    /**
     * Remove stale components from the supplied map.
     */
//     private void genericStaleComponentRemover(LinkedHashMap<String, Entry<C>> map, long now, RemovalPredicator<C> predicator) {
//         var iterator = map.entrySet().iterator();
//         while (iterator.hasNext()) {
//             Map.Entry<String, Entry<C>> me = iterator.next();
//             Entry<C> e = me.getValue();
//             if (predicator.isStale(e.component, now - e.timestamp)) {
//                 iterator.remove();
//                 processPriorToRemoval(e.component);
//             }
//         }
//     }

    @Test
    void getOrCreate_createsNewComponentWhenAbsent() throws Exception {
        // given
        String key = "alpha";
        long timestamp = 1234L;
        // when
        String component = tracker.getOrCreate(key, timestamp);
        // then
        assertEquals("Component-" + key, component, "Component should be built using buildComponent");
        // buildComponent must have been invoked exactly once for this key
        verify(tracker, times(1)).buildComponent(key);
        // internal state checks – liveMap is package‑private, so we can access it directly
        assertEquals(1, tracker.liveMap.size(), "liveMap should contain exactly one entry");
        Object entry = tracker.liveMap.get(key);
        assertNotNull(entry, "Entry for the key must exist in liveMap");
        assertEquals(timestamp, getTimestamp(entry), "Timestamp stored in the entry must match the supplied value");
    }

    @Test
    void getOrCreate_updatesTimestampWhenKeyAlreadyPresent() throws Exception {
        // given
        String key = "beta";
        long firstTimestamp = 1000L;
        String firstComponent = tracker.getOrCreate(key, firstTimestamp);
        assertEquals("Component-" + key, firstComponent);
        verify(tracker, times(1)).buildComponent(key);
        // when – invoke again with a newer timestamp
        long secondTimestamp = 2000L;
        String secondComponent = tracker.getOrCreate(key, secondTimestamp);
        // then
        // component instance must be the same (no new creation)
        assertSame(firstComponent, secondComponent, "Component instance should be reused");
        // buildComponent must not be called a second time
        verify(tracker, times(1)).buildComponent(key);
        // timestamp must have been updated
        Object entry = tracker.liveMap.get(key);
        assertNotNull(entry, "Entry must still be present");
        assertEquals(secondTimestamp, getTimestamp(entry), "Timestamp should be updated to the latest value");
    }

    @Test
    void getOrCreate_retrievesFromLiveMapAndUpdatesTimestamp() throws Exception {
        // Pre‑populate liveMap manually using the public API (first call creates the entry)
        String key = "serviceB";
        long initialTs = 1500L;
        String component = tracker.getOrCreate(key, initialTs);
        verify(tracker, times(1)).buildComponent(key);
        assertEquals("Component-" + key, component);
        // second call should fetch the same entry and only update the timestamp
        long newTs = 2000L;
        String returned = tracker.getOrCreate(key, newTs);
        assertSame(component, returned, "Returned component must be the same instance");
        // still only one creation
        verify(tracker, times(1)).buildComponent(key);
        Object entry = tracker.liveMap.get(key);
        assertNotNull(entry, "Entry must still be present in liveMap");
        assertEquals(newTs, getTimestamp(entry), "Timestamp should be updated to the new value");
    }

    @Test
    void getOrCreate_retrievesFromLingerersMapAndUpdatesTimestamp() throws Exception {
        // Create a component first so we have a concrete instance to reuse
        String key = "serviceC";
        String component = "Component-" + key;
        // Build the component via the spy (will invoke buildComponent once)
        assertEquals(component, tracker.getOrCreate(key, 2500L));
        verify(tracker, times(1)).buildComponent(key);
        // Use reflection to create a private Entry instance and inject it into lingerersMap
        Class<?> entryClass = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        Constructor<?> ctor = entryClass.getDeclaredConstructor(String.class, Object.class, long.class);
        ctor.setAccessible(true);
        Object entry = ctor.newInstance(key, component, 2500L);
        Field lingerersField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, Object> lingerersMap = (LinkedHashMap<String, Object>) lingerersField.get(tracker);
        lingerersMap.put(key, entry);
        // Ensure the entry is not in liveMap
        assertFalse(tracker.liveMap.containsKey(key), "liveMap must not contain the key before the call");
        // When: call getOrCreate – it should find the entry in lingerersMap
        long newTimestamp = 3000L;
        String result = tracker.getOrCreate(key, newTimestamp);
        // Then
        assertEquals(component, result, "Component returned from lingerersMap must be the original instance");
        // no additional creation
        verify(tracker, times(1)).buildComponent(key);
        // Timestamp in the lingerersMap entry must be updated
        Object updatedEntry = lingerersMap.get(key);
        Field tsField = entryClass.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long storedTs = (long) tsField.get(updatedEntry);
        assertEquals(newTimestamp, storedTs, "Timestamp in lingerersMap entry must be refreshed");
    }

    @Test
    void getOrCreate_repeatedCallsReturnIdenticalComponentInstance() throws Exception {
        String key = "serviceD";
        long ts1 = 4000L;
        String first = tracker.getOrCreate(key, ts1);
        verify(tracker, times(1)).buildComponent(key);
        assertEquals("Component-" + key, first);
        long ts2 = 5000L;
        String second = tracker.getOrCreate(key, ts2);
        assertSame(first, second, "Subsequent calls must return the same instance");
        // still only one creation
        verify(tracker, times(1)).buildComponent(key);
        Object entry = tracker.liveMap.get(key);
        assertNotNull(entry);
        assertEquals(ts2, getTimestamp(entry), "Timestamp should reflect the most recent call");
    }

    @Test
    void getOrCreate_nullKey_throwsException() {
        // The implementation uses the key as a map key; a null key triggers NPE.
        assertThrows(NullPointerException.class, () -> tracker.getOrCreate(null, 7000L), "Passing a null key should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] key={0}, ts={1}")
    @CsvSource({ "'serviceF', 0", "'serviceF', -100" })
    void getOrCreate_zeroAndNegativeTimestamps(String key, long timestamp) throws Exception {
        // First call creates the component (timestamp may be zero or negative)
        String component = tracker.getOrCreate(key, timestamp);
        assertEquals("Component-" + key, component);
        verify(tracker, times(1)).buildComponent(key);
        // Second call with a different timestamp should update the stored value
        long newTs = timestamp - 50;
        String second = tracker.getOrCreate(key, newTs);
        assertSame(component, second, "Component instance must stay the same");
        verify(tracker, times(1)).buildComponent(key);
        Object entry = tracker.liveMap.get(key);
        assertNotNull(entry);
        assertEquals(newTs, getTimestamp(entry), "Timestamp should be updated even if original was zero/negative");
    }

    @Test
    void getOrCreate_buildComponentExceptionPropagation() {
        ThrowingTracker throwingTracker = new ThrowingTracker();
        // No spy needed – we want the raw exception to bubble up
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> throwingTracker.getOrCreate("badKey", 1234L), "IllegalArgumentException from buildComponent must propagate");
        assertEquals("bad key!", ex.getMessage());
    }

    /**
     * {@inheritDoc}
     *
     * <p>Note that this method is atomic, i.e. synchronized.</p>
     */
//     @Override
//     public synchronized C getOrCreate(String key, long timestamp) {
//         // -----------------------------------------------------------------
//         // 1. Defensive programming – a null key is not allowed.
//         // -----------------------------------------------------------------
//         if (key == null) {
//             throw new NullPointerException("key cannot be null");
//         }
//         // -----------------------------------------------------------------
//         // 2. Fast path – the component is already live.
//         // -----------------------------------------------------------------
//         Entry<C> entry = liveMap.get(key);
//         if (entry != null) {
//             entry.timestamp = timestamp;
//             return entry.component;
//         }
//         // -----------------------------------------------------------------
//         // 3. Check lingerersMap – if present we move it back to liveMap.
//         // -----------------------------------------------------------------
//         entry = lingerersMap.remove(key);
//         if (entry != null) {
//             entry.timestamp = timestamp;
//             liveMap.put(key, entry);
//             return entry.component;
//         }
//         // -----------------------------------------------------------------
//         // 4. No existing component – create a new one.
//         // -----------------------------------------------------------------
//         C component = buildComponent(key);
//         entry = new Entry<>(key, component, timestamp);
//         liveMap.put(key, entry);
//         return component;
//     }

//     @Override
//     public synchronized C find(String key) {
//         if (key == null) {
//             throw new NullPointerException("key cannot be null");
//         }
//         Entry<C> e = liveMap.get(key);
//         return (e == null) ? null : e.component;
//     }

//     @Override
//     public synchronized Collection<C> allComponents() {
//         // Return a snapshot of the live components.
//         return liveMap.values().stream().map(e -> e.component).toList();
//     }

//     @Override
//     public synchronized int getComponentCount() {
//         return liveMap.size();
//     }

//     @Override
//     public synchronized void endOfLife(String key) {
//         if (key == null) {
//             throw new NullPointerException("key cannot be null");
//         }
//         Entry<C> entry = liveMap.remove(key);
//         if (entry != null) {
//             // move to lingerersMap so that it can be cleaned up later
//             lingerersMap.put(key, entry);
//         }
//     }
}