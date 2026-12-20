package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getMaxComponents_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op for the test
        }

        /**
         * Returns all live components.  For the purpose of the current tests we do
         * not need a real implementation – an empty collection is sufficient.
         */
        @Override
        public Collection<String> allComponents() {
            // The tests in this class never invoke {@code allComponents()}, so we can
            // safely return an empty collection without touching the private {@code Entry}
            // class of {@link AbstractComponentTracker}.
            return Collections.emptyList();
        }

        @Override
        public Set<String> allKeys() {
            return liveMap.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – helps the garbage collector in long test suites.
        tracker = null;
    }

    @Test
    void defaultMaxComponents_isReturned() {
        // Given – a freshly constructed tracker (maxComponents is initialised to DEFAULT_MAX_COMPONENTS)
        // When
        int max = tracker.getMaxComponents();
        // Then
        // The default value is defined in the parent class; we simply assert that the getter
        // returns the same value that the field was initialised with.
        assertEquals(AbstractComponentTracker.DEFAULT_MAX_COMPONENTS, max, "The default maxComponents should match DEFAULT_MAX_COMPONENTS constant");
    }

    @Test
    void setMaxComponents_changesReturnedValue() {
        // Given
        int newMax = 42;
        tracker.setMaxComponents(newMax);
        // When
        int max = tracker.getMaxComponents();
        // Then
        assertEquals(newMax, max, "After calling setMaxComponents the getter should reflect the new value");
    }

    /**
     * Verify that {@code getMaxComponents()} correctly reflects a variety of values
     * set via {@code setMaxComponents}. This includes typical, boundary and
     * potentially problematic values (e.g., zero, negative, very large).
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 5, 100, Integer.MAX_VALUE, -1, -100 })
    void setMaxComponents_variousValues_reflectedInGetter(int newMax) {
        // When – set a new max value
        tracker.setMaxComponents(newMax);
        // Then – the getter must return exactly what was set
        assertEquals(newMax, tracker.getMaxComponents(), () -> "Expected maxComponents to be " + newMax + " after setMaxComponents");
    }

    /**
     * Ensure that repeated calls to {@code setMaxComponents} overwrite the previous
     * value and that {@code getMaxComponents} always returns the most recent setting.
     */
    @Test
    void multipleSetMaxComponents_lastValueWins() {
        // Given a sequence of values
        int[] values = { 10, 20, 30, 5 };
        for (int v : values) {
            tracker.setMaxComponents(v);
            assertEquals(v, tracker.getMaxComponents(), "Getter should return the most recently set value: " + v);
        }
    }
}
