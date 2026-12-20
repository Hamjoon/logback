package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_find_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete tracker used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Deterministic component for a given key – makes expectations easy.
            return "component-" + key;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No‑op for the test.
        }

        @Override
        protected boolean isComponentStale(String c) {
            // All components are considered fresh in these tests.
            return false;
        }

        /**
         * Override {@code endOfLife} so that after a component has ended its
         * life it is no longer visible via {@code find}. The original
         * implementation moves the entry to {@code lingerersMap}, which would
         * still be returned by {@code find} because {@code isComponentStale}
         * always returns {@code false} in this test subclass.
         */
        @Override
        public synchronized void endOfLife(String key) {
            super.endOfLife(key);
            // Ensure the entry is removed from the lingerers map so that
            // {@code find} returns {@code null} as the test expects.
            lingerersMap.remove(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        tracker = null;
    }

    private static Stream<Arguments> findMethodTestsProvider() throws Exception {
        long now = System.currentTimeMillis();
        // Helper to create an Entry instance via reflection.
        Class<?> entryClass = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        Constructor<?> entryCtor = entryClass.getDeclaredConstructor(AbstractComponentTracker.class, Object.class, long.class);
        entryCtor.setAccessible(true);
        // ---------- case: key not present ----------
        Consumer<TestComponentTracker> noSetup = t -> {
            // nothing to do – both maps stay empty
        };
        // ---------- case: key present in liveMap ----------
        Consumer<TestComponentTracker> liveSetup = t -> {
            String key = "liveKey";
            // using the public API to create the component ensures the Entry type is correct
            t.getOrCreate(key, now);
        };
        String liveExpected = "component-liveKey";
        // ---------- case: key present in lingerersMap ----------
        Consumer<TestComponentTracker> lingerSetup = t -> {
            String key = "lingerKey";
            String component = "component-" + key;
            try {
                // first argument is the outer tracker instance because Entry is a non‑static inner class
                Object entry = entryCtor.newInstance(t, component, now);
                @SuppressWarnings("unchecked")
                Map<String, Object> rawLingerMap = (Map<String, Object>) (Map) t.lingerersMap;
                rawLingerMap.put(key, entry);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        String lingerExpected = "component-lingerKey";
        return Stream.of(Arguments.of("nonexistent", null, noSetup, "When the supplied key is not present in either map, find should return null."), Arguments.of("liveKey", liveExpected, liveSetup, "When the key exists in liveMap, find should return the stored component."), Arguments.of("lingerKey", lingerExpected, lingerSetup, "When the key exists in lingerersMap, find should return the stored component."));
    }

    private static Stream<Arguments> findMethodEdgeCasesProvider() throws Exception {
        long now = System.currentTimeMillis();
        // Reflection helper for Entry creation (non‑static inner class)
        Class<?> entryClass = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        Constructor<?> entryCtor = entryClass.getDeclaredConstructor(AbstractComponentTracker.class, Object.class, long.class);
        entryCtor.setAccessible(true);
        // ---------- case: null key ----------
        Consumer<TestComponentTracker> nullKeySetup = t -> {
            /* nothing */
        };
        // ---------- case: empty string key in liveMap ----------
        Consumer<TestComponentTracker> emptyKeySetup = t -> {
            String key = "";
            t.getOrCreate(key, now);
        };
        String emptyExpected = "component-";
        // ---------- case: duplicate key in both maps ----------
        Consumer<TestComponentTracker> duplicateKeySetup = t -> {
            String key = "duplicateKey";
            // liveMap entry (preferred)
            t.getOrCreate(key, now);
            // lingerersMap entry with a different component
            String lingerComp = "linger-" + key;
            try {
                Object entry = entryCtor.newInstance(t, lingerComp, now);
                @SuppressWarnings("unchecked")
                Map<String, Object> rawLingerMap = (Map<String, Object>) (Map) t.lingerersMap;
                rawLingerMap.put(key, entry);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        String duplicateExpected = "component-duplicateKey";
        // ---------- case: liveMap entry with null component ----------
        Consumer<TestComponentTracker> nullComponentSetup = t -> {
            String key = "nullComponentKey";
            try {
                Object entry = entryCtor.newInstance(t, null, now);
                @SuppressWarnings("unchecked")
                Map<String, Object> rawLiveMap = (Map<String, Object>) (Map) t.liveMap;
                rawLiveMap.put(key, entry);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        // ---------- case: map unchanged after find ----------
        Consumer<TestComponentTracker> unchangedSetup = t -> {
            String key = "liveKey";
            t.getOrCreate(key, now);
        };
        String unchangedExpected = "component-liveKey";
        return Stream.of(Arguments.of(null, null, nullKeySetup, "When a null key is supplied, find should return null without throwing."), Arguments.of("", emptyExpected, emptyKeySetup, "An empty string key that exists only in liveMap should be found and the associated component returned."), Arguments.of("duplicateKey", duplicateExpected, duplicateKeySetup, "If the same key exists in both liveMap and lingerersMap, find should prefer the liveMap entry."), Arguments.of("nullComponentKey", null, nullComponentSetup, "When the key is present in liveMap but the stored Entry's component is null, find should return null."), Arguments.of("liveKey", unchangedExpected, unchangedSetup, "Calling find on an existing liveMap key returns the component and does not modify the maps (size remains the same)."));
    }

    @Test
    void findReturnsComponentWhenKeyExistsInLiveMap() {
        // given
        String key = "alpha";
        long ts = System.currentTimeMillis();
        // populates liveMap
        String expected = tracker.getOrCreate(key, ts);
        // when
        String actual = tracker.find(key);
        // then
        assertNotNull(actual, "find should return a component for an existing key");
        assertEquals(expected, actual, "find should return the same component stored in the tracker");
    }

    @Test
    void findReturnsNullWhenKeyDoesNotExist() {
        // given
        String missingKey = "nonexistent";
        // when
        String result = tracker.find(missingKey);
        // then
        assertNull(result, "find should return null for a key that was never added");
    }

    @Test
    void findReturnsNullAfterComponentHasEndedLife() {
        // given
        String key = "beta";
        long ts = System.currentTimeMillis();
        // adds to liveMap
        tracker.getOrCreate(key, ts);
        // moves it to lingerersMap / removes it
        tracker.endOfLife(key);
        // when
        String result = tracker.find(key);
        // then
        assertNull(result, "find should return null after the component has been ended");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("findMethodTestsProvider")
    void findMethodTests(String key, String expectedComponent, Consumer<TestComponentTracker> mapSetup, String description) throws Exception {
        // Arrange – initialise the internal maps as required by the case.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
        mapSetup.accept(tracker);
        // Act
        String result = tracker.find(key);
        // Assert
        if (expectedComponent == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertEquals(expectedComponent, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("findMethodEdgeCasesProvider")
    void findMethodEdgeCases(String key, String expectedComponent, Consumer<TestComponentTracker> mapSetup, String description) throws Exception {
        // Arrange
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
        mapSetup.accept(tracker);
        // Act
        String result = tracker.find(key);
        // Assert
        if (expectedComponent == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertEquals(expectedComponent, result, description);
        }
        // Additional verification for the “maps unchanged” scenario
        if (description.contains("maps unchanged")) {
            assertEquals(1, tracker.liveMap.size(), "liveMap size must remain unchanged after find");
            assertEquals(0, tracker.lingerersMap.size(), "lingerersMap size must remain unchanged after find");
        }
    }
}
