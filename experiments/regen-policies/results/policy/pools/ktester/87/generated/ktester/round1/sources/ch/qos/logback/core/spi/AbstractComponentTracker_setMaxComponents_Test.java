package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_setMaxComponents_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For testing we simply return the key as the component.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No processing needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker for each test to avoid state leakage.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in long test suites.
        tracker = null;
    }

    @Test
    void setMaxComponents_updatesInternalField() {
        // GIVEN: the tracker has its default maxComponents value.
        int defaultMax = tracker.getMaxComponents();
        // WHEN: we set a new maxComponents value.
        int newMax = defaultMax + 5;
        tracker.setMaxComponents(newMax);
        // THEN: the getter reflects the newly set value.
        assertEquals(newMax, tracker.getMaxComponents(), "setMaxComponents should update the internal maxComponents field");
    }

    @Test
    void setMaxComponents_allowsZeroAndNegativeValues() {
        // The implementation does not guard against non‑positive values,
        // so we verify that the field can be set to such values without
        // throwing an exception.
        // WHEN: set to zero
        tracker.setMaxComponents(0);
        // THEN: getter returns zero
        assertEquals(0, tracker.getMaxComponents(), "maxComponents should be settable to zero");
        // WHEN: set to a negative number
        int negative = -10;
        tracker.setMaxComponents(negative);
        // THEN: getter returns the negative value
        assertEquals(negative, tracker.getMaxComponents(), "maxComponents should be settable to a negative value");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 10, 100, Integer.MAX_VALUE })
    void setMaxComponents_handlesVariousPositiveValues(int input) {
        // Verify that a wide range of positive integers can be stored.
        tracker.setMaxComponents(input);
        assertEquals(input, tracker.getMaxComponents(), () -> "Expected maxComponents to be " + input);
    }
}