package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Collection;
import java.lang.reflect.Field;

class AbstractComponentTracker_endOfLife_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation of the abstract tracker for testing purposes.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the test a component is just the key itself.
            return key;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No‑op for the test.
        }

        @Override
        protected boolean isComponentStale(String component) {
            // Never stale – removal logic is not exercised here.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
        // Ensure the internal maps are empty before each test.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
    }

    @Test
    void endOfLife_movesEntryFromLiveToLingerers_whenKeyExists() {
        // given
        String key = "componentA";
        long ts = System.currentTimeMillis();
        // populates liveMap
        tracker.getOrCreate(key, ts);
        assertTrue(tracker.liveMap.containsKey(key), "liveMap should contain the key before endOfLife");
        assertFalse(tracker.lingerersMap.containsKey(key), "lingerersMap should not contain the key before endOfLife");
        // when
        tracker.endOfLife(key);
        // then
        assertFalse(tracker.liveMap.containsKey(key), "liveMap should no longer contain the key after endOfLife");
        assertTrue(tracker.lingerersMap.containsKey(key), "lingerersMap should contain the key after endOfLife");
    }

    @Test
    void endOfLife_doesNothing_whenKeyDoesNotExist() {
        // given
        String existingKey = "present";
        String missingKey = "absent";
        tracker.getOrCreate(existingKey, System.currentTimeMillis());
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        // when
        tracker.endOfLife(missingKey);
        // then
        assertEquals(liveSizeBefore, tracker.liveMap.size(), "liveMap size must stay unchanged");
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must stay unchanged");
        assertTrue(tracker.liveMap.containsKey(existingKey), "original entry must still be in liveMap");
    }

    /**
     * -------------------------------------------------------------
     *  Parameterized test – several keys that are not present.
     *  -------------------------------------------------------------
     */
    @ParameterizedTest
    @ValueSource(strings = { "foo", "bar", "baz" })
    void endOfLife_noChange_forVariousMissingKeys(String missingKey) {
        // given – populate liveMap with a different key
        tracker.getOrCreate("someOtherKey", System.currentTimeMillis());
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        // when
        tracker.endOfLife(missingKey);
        // then
        assertEquals(liveSizeBefore, tracker.liveMap.size(), () -> "liveMap size must stay unchanged for missing key: " + missingKey);
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), () -> "lingerersMap size must stay unchanged for missing key: " + missingKey);
    }

    /**
     * -------------------------------------------------------------
     *  Edge case – calling endOfLife twice on the same key.
     *  The second call should behave like the “key not present” case.
     *  -------------------------------------------------------------
     */
    @Test
    void endOfLife_secondCallHasNoEffect() {
        // given
        String key = "dupKey";
        tracker.getOrCreate(key, System.currentTimeMillis());
        // first call moves the entry to lingerersMap
        tracker.endOfLife(key);
        assertFalse(tracker.liveMap.containsKey(key));
        assertTrue(tracker.lingerersMap.containsKey(key));
        int liveSizeAfterFirst = tracker.liveMap.size();
        int lingerSizeAfterFirst = tracker.lingerersMap.size();
        // when – call again
        tracker.endOfLife(key);
        // then – maps must stay exactly as they were after the first call
        assertEquals(liveSizeAfterFirst, tracker.liveMap.size(), "liveMap size must remain unchanged after second endOfLife");
        assertEquals(lingerSizeAfterFirst, tracker.lingerersMap.size(), "lingerersMap size must remain unchanged after second endOfLife");
        assertFalse(tracker.liveMap.containsKey(key), "liveMap must still not contain the key");
        assertTrue(tracker.lingerersMap.containsKey(key), "lingerersMap must still contain the key");
    }

    /**
     * -------------------------------------------------------------
     *  Edge case – null or empty string as key.
     *  LinkedHashMap permits null keys, but our tracker does not add
     *  any entry for such keys; therefore endOfLife should be a no‑op.
     *  -------------------------------------------------------------
     */
    @ParameterizedTest
    @NullAndEmptySource
    void endOfLife_handlesNullOrEmptyKeyGracefully(String key) {
        // given – ensure maps are empty
        assertTrue(tracker.liveMap.isEmpty(), "liveMap should start empty");
        assertTrue(tracker.lingerersMap.isEmpty(), "lingerersMap should start empty");
        // when – should not throw any exception
        assertDoesNotThrow(() -> tracker.endOfLife(key), "endOfLife must not throw for null/empty key");
        // then – both maps remain unchanged
        assertTrue(tracker.liveMap.isEmpty(), "liveMap must stay empty after endOfLife with null/empty key");
        assertTrue(tracker.lingerersMap.isEmpty(), "lingerersMap must stay empty after endOfLife with null/empty key");
    }

    /**
     * -------------------------------------------------------------
     *  Sanity check – the component returned by getOrCreate is the same
     *  object that ends up in lingerersMap after endOfLife.
     *  -------------------------------------------------------------
     */
    @Test
    void endOfLife_preservesComponentInstance()throws Exception {
        // given
        String key = "sameInstance";
        long ts = System.currentTimeMillis();
        // component == key for this test
        String component = tracker.getOrCreate(key, ts);
        // when
        tracker.endOfLife(key);
        // then
        assertFalse(tracker.liveMap.containsKey(key), "liveMap should be empty for the key");
        assertTrue(tracker.lingerersMap.containsKey(key), "lingerersMap should contain the key");
        // Retrieve the entry from lingerersMap via reflection (Entry is private)
        Object entry = tracker.lingerersMap.get(key);
        assertNotNull(entry, "Entry in lingerersMap must not be null");
        Field componentField = entry.getClass().getDeclaredField("component");
        componentField.setAccessible(true);
        Object componentInEntry = componentField.get(entry);
        assertEquals(component, componentInEntry, "Component instance must be preserved after moving to lingerersMap");
    }
}