package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

class AbstractComponentTracker_endOfLife_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete tracker used only for the tests.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Return a simple string that identifies the component.
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // Staleness is irrelevant for these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects needed for the tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    /**
     * Creates an instance of the private {@code AbstractComponentTracker.Entry} class.
     */
    private static Object createEntry(Object component, long timestamp) {
        try {
            // The inner class is private, so we load it by its binary name.
            Class<?> entryClass = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
            Constructor<?> ctor = entryClass.getDeclaredConstructor(Object.class, long.class);
            ctor.setAccessible(true);
            return ctor.newInstance(component, timestamp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the {@code component} field value from an {@code Entry} instance.
     */
    private static Object getComponentFromEntry(Object entry) {
        try {
            Field componentField = entry.getClass().getDeclaredField("component");
            componentField.setAccessible(true);
            return componentField.get(entry);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void endOfLife_movesExistingEntryToLingerersMap() {
        // given: a key that exists in liveMap
        String key = "testKey";
        long timestamp = System.currentTimeMillis();
        // populates liveMap
        String component = tracker.getOrCreate(key, timestamp);
        assertTrue(tracker.liveMap.containsKey(key), "liveMap should contain the key before endOfLife");
        assertFalse(tracker.lingerersMap.containsKey(key), "lingerersMap should not contain the key before endOfLife");
        // when: endOfLife is invoked
        tracker.endOfLife(key);
        // then: the entry is removed from liveMap and added to lingerersMap
        assertFalse(tracker.liveMap.containsKey(key), "liveMap should no longer contain the key after endOfLife");
        assertTrue(tracker.lingerersMap.containsKey(key), "lingerersMap should contain the key after endOfLife");
        // the stored component must be the same instance that was created earlier
        Object lingerEntry = tracker.lingerersMap.get(key);
        assertNotNull(lingerEntry, "Linger entry must not be null");
        assertEquals(component, getComponentFromEntry(lingerEntry), "Component stored in lingerersMap must be the original component");
    }

    @Test
    void endOfLife_noOpWhenKeyAbsent() {
        // given: a key that is NOT present in either map
        String absentKey = "absentKey";
        assertFalse(tracker.liveMap.containsKey(absentKey), "liveMap should not contain the absent key");
        assertFalse(tracker.lingerersMap.containsKey(absentKey), "lingerersMap should not contain the absent key");
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        // when: endOfLife is called with a non‑existent key
        tracker.endOfLife(absentKey);
        // then: both maps remain unchanged
        assertEquals(liveSizeBefore, tracker.liveMap.size(), "liveMap size must remain unchanged");
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must remain unchanged");
        assertFalse(tracker.liveMap.containsKey(absentKey), "liveMap still must not contain the absent key");
        assertFalse(tracker.lingerersMap.containsKey(absentKey), "lingerersMap still must not contain the absent key");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("endOfLife with null or empty string key performs no‑op")
    void endOfLife_nullOrEmptyKey_noChange(String key) {
        // Prepare a normal entry to ensure other map content stays untouched
        String otherKey = "other";
        tracker.getOrCreate(otherKey, System.currentTimeMillis());
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        // Act
        tracker.endOfLife(key);
        // Assert – maps unchanged
        assertEquals(liveSizeBefore, tracker.liveMap.size(), "liveMap size must remain unchanged for key: " + key);
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must remain unchanged for key: " + key);
        assertFalse(tracker.liveMap.containsKey(key), "liveMap must not contain the key: " + key);
        assertFalse(tracker.lingerersMap.containsKey(key), "lingerersMap must not contain the key: " + key);
    }

    @Test
    @DisplayName("endOfLife moves an existing empty‑string key")
    void endOfLife_movesEmptyStringKeyWhenPresent() {
        String emptyKey = "";
        long ts = System.currentTimeMillis();
        // puts it into liveMap
        String component = tracker.getOrCreate(emptyKey, ts);
        assertTrue(tracker.liveMap.containsKey(emptyKey));
        assertFalse(tracker.lingerersMap.containsKey(emptyKey));
        tracker.endOfLife(emptyKey);
        assertFalse(tracker.liveMap.containsKey(emptyKey), "empty key should be removed from liveMap");
        assertTrue(tracker.lingerersMap.containsKey(emptyKey), "empty key should be present in lingerersMap");
        assertEquals(component, getComponentFromEntry(tracker.lingerersMap.get(emptyKey)), "Component stored for empty key must be the original component");
    }

    @Test
    @DisplayName("endOfLife does nothing when empty‑string key is absent")
    void endOfLife_noOpWhenEmptyStringKeyAbsent() {
        String emptyKey = "";
        assertFalse(tracker.liveMap.containsKey(emptyKey));
        assertFalse(tracker.lingerersMap.containsKey(emptyKey));
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        tracker.endOfLife(emptyKey);
        assertEquals(liveSizeBefore, tracker.liveMap.size());
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size());
    }

    @Test
    @DisplayName("endOfLife overwrites an existing lingerer entry (duplicateKey case)")
    void endOfLife_duplicateKey_overwritesLingerer() {
        String key = "duplicateKey";
        // 1. Put an entry directly into lingerersMap via reflection (raw map to avoid generic compile‑time check)
        String oldComponent = "oldComponent-" + key;
        ((LinkedHashMap) tracker.lingerersMap).put(key, createEntry(oldComponent, 1L));
        // 2. Put a different entry into liveMap via getOrCreate
        String newComponent = tracker.getOrCreate(key, System.currentTimeMillis());
        // sanity checks
        assertTrue(tracker.liveMap.containsKey(key));
        assertTrue(tracker.lingerersMap.containsKey(key));
        assertEquals(oldComponent, getComponentFromEntry(tracker.lingerersMap.get(key)));
        // Act
        tracker.endOfLife(key);
        // Assert – liveMap no longer contains the key
        assertFalse(tracker.liveMap.containsKey(key));
        // lingerersMap now contains the *new* component
        Object lingerEntry = tracker.lingerersMap.get(key);
        assertNotNull(lingerEntry);
        assertEquals(newComponent, getComponentFromEntry(lingerEntry), "LingerersMap should be overwritten with the component removed from liveMap");
    }

    @Test
    @DisplayName("endOfLife moves only the specified key when multiple entries exist")
    void endOfLife_movesOnlySpecifiedKeyAmongMultiple() {
        // Populate liveMap with three distinct keys
        String key1 = "key1";
        String key2 = "key2";
        String key3 = "key3";
        String comp1 = tracker.getOrCreate(key1, System.currentTimeMillis());
        String comp2 = tracker.getOrCreate(key2, System.currentTimeMillis());
        String comp3 = tracker.getOrCreate(key3, System.currentTimeMillis());
        // Ensure all three are present
        assertTrue(tracker.liveMap.containsKey(key1));
        assertTrue(tracker.liveMap.containsKey(key2));
        assertTrue(tracker.liveMap.containsKey(key3));
        // Act: move only key2
        tracker.endOfLife(key2);
        // key2 must be removed from liveMap and placed in lingerersMap
        assertFalse(tracker.liveMap.containsKey(key2));
        assertTrue(tracker.lingerersMap.containsKey(key2));
        assertEquals(comp2, getComponentFromEntry(tracker.lingerersMap.get(key2)));
        // other keys stay untouched
        assertTrue(tracker.liveMap.containsKey(key1));
        assertTrue(tracker.liveMap.containsKey(key3));
        assertFalse(tracker.lingerersMap.containsKey(key1));
        assertFalse(tracker.lingerersMap.containsKey(key3));
    }

//     @Test
//     @DisplayName("endOfLife no‑op when key is already only in lingerersMap")
//     void endOfLife_alreadyMoved_noChange() {
//         String key = "alreadyMoved";
//         // Directly put an entry into lingerersMap via reflection
//         String component = "component-" + key;
//         tracker.lingerersMap.put(key, createEntry(component, 123L));
//         // Ensure liveMap does NOT contain the key
//         assertFalse(tracker.liveMap.containsKey(key));
//         assertTrue(tracker.lingerersMap.containsKey(key));
//         int liveSizeBefore = tracker.liveMap.size();
//         int lingerSizeBefore = tracker.lingerersMap.size();
//         // Act
//         tracker.endOfLife(key);
//         // Assert – maps unchanged
//         assertEquals(liveSizeBefore, tracker.liveMap.size());
//         assertEquals(lingerSizeBefore, tracker.lingerersMap.size());
//         assertFalse(tracker.liveMap.containsKey(key));
//         assertTrue(tracker.lingerersMap.containsKey(key));
//         assertEquals(component, getComponentFromEntry(tracker.lingerersMap.get(key)));
//     }

    @ParameterizedTest
    @ValueSource(strings = { "   ", "\t", "\n" })
    @DisplayName("endOfLife handles whitespace‑only keys correctly")
    void endOfLife_whitespaceKey_behaviour(String whitespaceKey) {
        // Case 1: key absent – should be a no‑op
        assertFalse(tracker.liveMap.containsKey(whitespaceKey));
        assertFalse(tracker.lingerersMap.containsKey(whitespaceKey));
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        tracker.endOfLife(whitespaceKey);
        assertEquals(liveSizeBefore, tracker.liveMap.size(), "liveMap size must stay the same when whitespace key is absent");
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must stay the same when whitespace key is absent");
        // Case 2: key present in liveMap – should be moved
        String component = tracker.getOrCreate(whitespaceKey, System.currentTimeMillis());
        assertTrue(tracker.liveMap.containsKey(whitespaceKey));
        assertFalse(tracker.lingerersMap.containsKey(whitespaceKey));
        tracker.endOfLife(whitespaceKey);
        assertFalse(tracker.liveMap.containsKey(whitespaceKey), "whitespace key should be removed from liveMap");
        assertTrue(tracker.lingerersMap.containsKey(whitespaceKey), "whitespace key should be present in lingerersMap");
        assertEquals(component, getComponentFromEntry(tracker.lingerersMap.get(whitespaceKey)), "Component stored for whitespace key must be the original component");
    }
}