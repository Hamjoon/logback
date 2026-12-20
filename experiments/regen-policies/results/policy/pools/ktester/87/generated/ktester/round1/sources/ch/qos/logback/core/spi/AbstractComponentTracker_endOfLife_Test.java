package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Method;
// <-- added import
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_endOfLife_Test {

    private TestComponentTracker tracker;

    /**
     * Helper to obtain the current test instance's tracker for use inside the
     * lambda expressions of the parameterized test. JUnit creates a new instance
     * of the test class for each test method, so a static holder is safe here.
     */
    private static AbstractComponentTracker_endOfLife_Test currentInstance;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of the test the component is just the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // Staleness is irrelevant for the endOfLife tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
        currentInstance = this;
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        tracker = null;
    }

    private static Stream<Arguments> provideKeysForEndOfLife() {
        return Stream.of(// Existing key – expect move from liveMap to lingerersMap.
        Arguments.of("componentA", (Runnable) () -> {
            // After the call the key must be in lingerersMap and not in liveMap.
            Assertions.assertFalse(AbstractComponentTracker_endOfLife_Test.trackerInstance().liveMap.containsKey("componentA"));
            Assertions.assertTrue(AbstractComponentTracker_endOfLife_Test.trackerInstance().lingerersMap.containsKey("componentA"));
        }), // Non‑existing key – expect no changes.
        Arguments.of("nonExistingKey", (Runnable) () -> {
            Assertions.assertEquals(0, AbstractComponentTracker_endOfLife_Test.trackerInstance().liveMap.size(), "liveMap should stay empty");
            Assertions.assertEquals(0, AbstractComponentTracker_endOfLife_Test.trackerInstance().lingerersMap.size(), "lingerersMap should stay empty");
        }), // Null key – expect no changes.
        Arguments.of(null, (Runnable) () -> {
            Assertions.assertEquals(0, AbstractComponentTracker_endOfLife_Test.trackerInstance().liveMap.size(), "liveMap should stay empty when null key is used");
            Assertions.assertEquals(0, AbstractComponentTracker_endOfLife_Test.trackerInstance().lingerersMap.size(), "lingerersMap should stay empty when null key is used");
        }));
    }

    private static TestComponentTracker trackerInstance() {
        return currentInstance.tracker;
    }

    @Test
    void endOfLife_movesEntryFromLiveMapToLingerersMap_whenKeyExists() throws Exception {
        // GIVEN
        String key = "componentA";
        long now = System.currentTimeMillis();
        // Use the public API to create an entry; this puts the entry into liveMap.
        String component = tracker.getOrCreate(key, now);
        assertNotNull(component);
        assertTrue(tracker.liveMap.containsKey(key));
        assertFalse(tracker.lingerersMap.containsKey(key));
        // WHEN
        tracker.endOfLife(key);
        // THEN
        // The entry must have been removed from liveMap.
        assertFalse(tracker.liveMap.containsKey(key), "liveMap should no longer contain the key after endOfLife");
        // And placed into lingerersMap.
        assertTrue(tracker.lingerersMap.containsKey(key), "lingerersMap should contain the key after endOfLife");
        // The stored entry object must be the same as the one that was originally created.
        Object lingerEntry = tracker.lingerersMap.get(key);
        assertNotNull(lingerEntry, "Lingerer entry should not be null");
        // -----------------------------------------------------------------
        // The original test tried to invoke a non‑existent Entry#getComponent()
        // method via reflection, which caused a NoSuchMethodException.
        // Instead we obtain the private 'component' field directly.
        // -----------------------------------------------------------------
        Field componentField = lingerEntry.getClass().getDeclaredField("component");
        componentField.setAccessible(true);
        Object componentFromEntry = componentField.get(lingerEntry);
        // -----------------------------------------------------------------
        assertEquals(component, componentFromEntry, "Component stored in lingerersMap must be the same as the original");
    }

    @Test
    void endOfLife_isNoOp_whenKeyDoesNotExist() {
        // GIVEN
        String existingKey = "present";
        String missingKey = "absent";
        tracker.getOrCreate(existingKey, System.currentTimeMillis());
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        // WHEN
        tracker.endOfLife(missingKey);
        // THEN
        // No changes to either map.
        assertEquals(liveSizeBefore, tracker.liveMap.size(), "liveMap size must stay unchanged");
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must stay unchanged");
        assertTrue(tracker.liveMap.containsKey(existingKey), "Existing entry must still be present");
        assertFalse(tracker.lingerersMap.containsKey(missingKey), "Missing key must not appear in lingerersMap");
    }

    @Test
    void endOfLife_multipleCallsForSameKey_keepOnlyOneLingerer() {
        // GIVEN
        String key = "dupKey";
        tracker.getOrCreate(key, System.currentTimeMillis());
        // First call moves it to lingerersMap.
        tracker.endOfLife(key);
        assertFalse(tracker.liveMap.containsKey(key));
        assertTrue(tracker.lingerersMap.containsKey(key));
        int lingerSizeAfterFirst = tracker.lingerersMap.size();
        // WHEN: call endOfLife again for the same key.
        tracker.endOfLife(key);
        // THEN: lingerersMap size must stay the same (no duplicate entry).
        assertEquals(lingerSizeAfterFirst, tracker.lingerersMap.size(), "Calling endOfLife twice for the same key must not create duplicate lingerers");
        assertTrue(tracker.lingerersMap.containsKey(key), "Key must still be present in lingerersMap");
    }

    /**
     * Verifies that passing {@code null} as the key results in a no‑op.
     * {@code LinkedHashMap.remove(null)} returns {@code null} when no null key is stored,
     * therefore the method should simply return without side‑effects.
     */
    @Test
    void endOfLife_isNoOp_whenKeyIsNull() {
        // GIVEN
        // Populate the tracker with a regular entry to ensure the maps are not empty.
        tracker.getOrCreate("someKey", System.currentTimeMillis());
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();
        // WHEN
        tracker.endOfLife(null);
        // THEN
        assertEquals(liveSizeBefore, tracker.liveMap.size(), "liveMap size must remain unchanged when null key is supplied");
        assertEquals(lingerSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must remain unchanged when null key is supplied");
    }

    /**
     * Parameterized test that covers the three scenarios described in the JSON
     * test specification: existing key, non‑existing key, and {@code null} key.
     * The assertions delegate to the dedicated test methods above to keep the
     * logic clear.
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("provideKeysForEndOfLife")
    void endOfLife_parameterizedBehaviour(String key, Runnable verification) {
        // GIVEN
        if (key != null && !"nonExistingKey".equals(key)) {
            // Populate tracker only when we expect the key to exist.
            tracker.getOrCreate(key, System.currentTimeMillis());
        }
        // WHEN
        tracker.endOfLife(key);
        // THEN
        verification.run();
    }
}
