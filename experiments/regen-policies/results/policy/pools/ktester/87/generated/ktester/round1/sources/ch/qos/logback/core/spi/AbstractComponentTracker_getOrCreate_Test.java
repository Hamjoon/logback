package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getOrCreate_Test {

    private StringComponentTracker tracker;

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components.  The implementation simply
     * creates a component by concatenating a prefix with the supplied key.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component for testing
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // not used in the getOrCreate tests
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op for the tests
        }
    }

    /**
     * Concrete tracker used for the majority of tests.
     * It builds a deterministic component string prefixed with {@code "Component-"}.
     * It also injects special behaviours for a few keys required by the
     * exception‑handling test cases.
     */
    private static class TestStringComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Special behaviours required by the test data
            if ("illegalKey".equals(key)) {
                throw new IllegalArgumentException("illegal key");
            }
            if ("runtimeKey".equals(key)) {
                throw new RuntimeException("runtime failure");
            }
            if ("nullComponentKey".equals(key)) {
                // simulate a component that cannot be created
                return null;
            }
            // Normal deterministic component
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // not relevant for getOrCreate tests
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
//         tracker = new TestStringComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the internal maps to avoid cross‑test contamination.
        // The maps are package‑private, so we can access them directly.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
    }

    /**
     * Retrieves the private {@code Entry} instance stored under {@code key} in the given map.
     */
    private Object getEntryFromMap(Map<String, ?> map, String key) throws Exception {
        return map.get(key);
    }

    /**
     * Extracts the {@code timestamp} field from a private {@code Entry} instance.
     */
    private long getTimestamp(Object entry) throws Exception {
        Field tsField = entry.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        return (long) tsField.get(entry);
    }

    private void assertComponentCreatedWithTimestamp(String key, long ts) throws Exception {
        String comp = tracker.getOrCreate(key, ts);
        assertEquals("Component-" + key, comp);
        Object entry = getEntryFromMap(tracker.liveMap, key);
        assertNotNull(entry);
        assertEquals(ts, getTimestamp(entry));
    }

    /* --------------------------------------------------------------------- *
     * Utility to create a private Entry instance via reflection.
     * --------------------------------------------------------------------- */
    private Object createEntry(String key, String component, long timestamp) throws Exception {
        Class<?> entryClass = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        java.lang.reflect.Constructor<?> ctor = entryClass.getDeclaredConstructor(String.class, Object.class, long.class);
        ctor.setAccessible(true);
        return ctor.newInstance(key, component, timestamp);
    }

    @Test
    void getOrCreate_createsNewEntryWhenKeyAbsent() {
        // GIVEN
        String key = "alpha";
        long timestamp = 1_000L;
        // WHEN
        String component = tracker.getOrCreate(key, timestamp);
        // THEN
        assertEquals("Component-" + key, component, "Component should be created by buildComponent");
        // The entry must be stored in the liveMap with the correct timestamp.
        // raw access, Entry is private
        Object entry = tracker.liveMap.get(key);
        assertNotNull(entry, "Entry should be present in liveMap after creation");
        assertEquals(timestamp, getTimestamp(entry), "Timestamp of the new entry must match the supplied value");
        assertEquals(component, getComponent(entry), "Component stored in the entry must be the one returned");
    }

    @Test
    void getOrCreate_returnsExistingComponentAndUpdatesTimestamp() {
        // GIVEN
        String key = "beta";
        long firstTimestamp = 2_000L;
        long secondTimestamp = 5_000L;
        // First call creates the component.
        String firstComponent = tracker.getOrCreate(key, firstTimestamp);
        assertEquals("Component-" + key, firstComponent);
        Object entryAfterFirst = tracker.liveMap.get(key);
        assertNotNull(entryAfterFirst);
        assertEquals(firstTimestamp, getTimestamp(entryAfterFirst));
        // WHEN – call again with the same key but a newer timestamp.
        String secondComponent = tracker.getOrCreate(key, secondTimestamp);
        // THEN
        assertSame(firstComponent, secondComponent, "The same component instance must be returned for an existing key");
        Object entryAfterSecond = tracker.liveMap.get(key);
        assertNotNull(entryAfterSecond, "Entry must still be present after the second call");
        assertEquals(secondTimestamp, getTimestamp(entryAfterSecond), "Timestamp must be updated to the value supplied in the second call");
    }

    /**
     * Extracts the {@code component} field from a private {@code Entry} instance.
     */
    @SuppressWarnings("unchecked")
    private <C> C getComponent(Object entry) throws Exception {
        Field compField = entry.getClass().getDeclaredField("component");
        compField.setAccessible(true);
        return (C) compField.get(entry);
    }

    @Test
    void getOrCreate_updatesTimestampWhenKeyInLingerersMap() throws Exception {
        // GIVEN
        String key = "lingerKey";
        long initialTs = 1500L;
        // Manually insert an entry into lingerersMap (simulating a stale component)
        String component = "Component-" + key;
        Object lingerEntry = createEntry(key, component, initialTs);
        ((Map) tracker.lingerersMap).put(key, lingerEntry);
        // WHEN – call getOrCreate with a newer timestamp
        long newTs = 3000L;
        String returned = tracker.getOrCreate(key, newTs);
        // THEN
        assertEquals(component, returned);
        // Entry should stay in lingerersMap (no movement to liveMap)
        assertTrue(tracker.lingerersMap.containsKey(key), "Entry must remain in lingerersMap");
        assertFalse(tracker.liveMap.containsKey(key), "Entry must not be moved to liveMap");
        Object stored = getEntryFromMap(tracker.lingerersMap, key);
        assertEquals(newTs, getTimestamp(stored), "Timestamp must be updated in lingerersMap");
    }

    @Test
    void getOrCreate_handlesNullKeyWhenAbsent() throws Exception {
        // GIVEN
        String key = null;
        long timestamp = 0L;
        // WHEN
        String component = tracker.getOrCreate(key, timestamp);
        // THEN
        // "Component-null"
        assertEquals("Component-" + key, component);
        Object entry = getEntryFromMap(tracker.liveMap, null);
        assertNotNull(entry);
        assertEquals(timestamp, getTimestamp(entry));
        assertEquals(component, getComponent(entry));
    }

    @Test
    void getOrCreate_liveMapTakesPrecedenceOverLingerersMap() throws Exception {
        // GIVEN
        String key = "duplicateKey";
        // liveMap entry
        String liveComp = "Component-live-" + key;
        Object liveEntry = createEntry(key, liveComp, 111L);
        ((Map) tracker.liveMap).put(key, liveEntry);
        // lingerersMap entry with a different component
        String lingerComp = "Component-" + key;
        Object lingerEntry = createEntry(key, lingerComp, 222L);
        ((Map) tracker.lingerersMap).put(key, lingerEntry);
        // WHEN
        long newTs = 12345L;
        String result = tracker.getOrCreate(key, newTs);
        // THEN
        assertEquals(liveComp, result, "Component from liveMap must be returned");
        // liveMap entry timestamp updated
        Object updatedLive = getEntryFromMap(tracker.liveMap, key);
        assertEquals(newTs, getTimestamp(updatedLive));
        // lingerersMap entry untouched
        Object untouchedLinger = getEntryFromMap(tracker.lingerersMap, key);
        assertEquals(222L, getTimestamp(untouchedLinger));
    }

    @Test
    void getOrCreate_timestampEdgeValues_newKey() throws Exception {
        // zero timestamp
        assertComponentCreatedWithTimestamp("zeroTimestamp", 0L);
        // negative timestamp
        assertComponentCreatedWithTimestamp("negativeTimestamp", -1L);
        // Long.MAX_VALUE timestamp
        assertComponentCreatedWithTimestamp("maxLongTimestamp", Long.MAX_VALUE);
    }

    @Test
    void getOrCreate_timestampUpdateDoesNotChangeMapSize() throws Exception {
        // First call – creates entry
        String key = "sizeCheckKey";
        tracker.getOrCreate(key, 100L);
        assertEquals(1, tracker.liveMap.size(), "Map size should be 1 after creation");
        // Second call – same key, different timestamp
        tracker.getOrCreate(key, 200L);
        assertEquals(1, tracker.liveMap.size(), "Map size must remain 1 after timestamp update");
    }

    @Test
    void getOrCreate_repeatedCallsReturnSameInstance() {
        String key = "repeatKey";
        String first = tracker.getOrCreate(key, 10L);
        String second = tracker.getOrCreate(key, 20L);
        assertSame(first, second, "Repeated calls must return the identical component instance");
    }

    @Test
    void getOrCreate_propagatesIllegalArgumentExceptionFromBuildComponent() {
        assertThrows(IllegalArgumentException.class, () -> tracker.getOrCreate("illegalKey", 123L));
    }

    @Test
    void getOrCreate_propagatesRuntimeExceptionFromBuildComponent() {
        assertThrows(RuntimeException.class, () -> tracker.getOrCreate("runtimeKey", 456L));
    }

    @Test
    void getOrCreate_allowsNullComponentReturnedByBuildComponent() throws Exception {
        String key = "nullComponentKey";
        String result = tracker.getOrCreate(key, 0L);
        assertNull(result, "Component should be null when buildComponent returns null");
        Object entry = getEntryFromMap(tracker.liveMap, key);
        assertNotNull(entry);
        assertNull(getComponent(entry), "Stored component inside Entry must be null");
    }
}