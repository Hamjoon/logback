package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_find_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // The component is just a string that contains the key.
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale for the purpose of these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects required.
        }

        /**
         * {@inheritDoc}
         *
         * The {@code Entry} class and its fields are private in {@link AbstractComponentTracker},
         * therefore we obtain the component values via reflection.
         */
        @Override
        public Collection<String> allComponents() {
            // Use a raw/unchecked stream to avoid referencing the private Entry type.
            return ((Collection<?>) liveMap.values()).stream().map(entryObj -> {
                try {
                    java.lang.reflect.Field f = entryObj.getClass().getDeclaredField("component");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    String component = (String) f.get(entryObj);
                    return component;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).toList();
        }

        @Override
        public Set<String> allKeys() {
            return liveMap.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        tracker = null;
    }

    /**
     * Provides keys that are either {@code null} or an empty string.
     * Both cases are expected to result in {@code find} returning {@code null}
     * because such keys are never stored in either map.
     */
    private static Stream<String> nullOrEmptyKeyProvider() {
        return Stream.of(null, "");
    }

    @Test
    @DisplayName("find returns null when the key is absent from both maps")
    void findReturnsNullWhenAbsent() {
        // Given: a fresh tracker with no entries
        // When
        String result = tracker.find("missing-key");
        // Then
        assertNull(result, "find should return null for a key that does not exist");
    }

    @Test
    @DisplayName("find returns the component when the key exists in the live map")
    void findReturnsComponentFromLiveMap() {
        // Given
        String key = "liveKey";
        String expectedComponent = tracker.getOrCreate(key, System.currentTimeMillis());
        // When
        String actual = tracker.find(key);
        // Then
        assertEquals(expectedComponent, actual, "find should return the component stored in the live map");
    }

    @Test
    @DisplayName("find returns the component when the key exists in the lingerers map")
    void findReturnsComponentFromLingerersMap() {
        // Given
        String key = "lingerKey";
        String component = tracker.getOrCreate(key, System.currentTimeMillis());
        // Move the entry to the lingerers map
        tracker.endOfLife(key);
        // When
        String actual = tracker.find(key);
        // Then
        assertEquals(component, actual, "find should return the component stored in the lingerers map");
    }

    @ParameterizedTest(name = "find returns null for key=''{0}''")
    @MethodSource("nullOrEmptyKeyProvider")
    @DisplayName("find returns null when key is null or empty")
    void findReturnsNullForNullOrEmptyKey(String key) {
        // When
        String result = tracker.find(key);
        // Then
        assertNull(result, "find should return null for a null or empty key");
    }
}
