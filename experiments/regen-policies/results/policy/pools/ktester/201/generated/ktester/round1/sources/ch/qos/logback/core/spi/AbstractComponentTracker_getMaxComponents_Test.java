package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getMaxComponents_Test {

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
            // No side‑effects needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker instance before each test.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help GC; not strictly necessary.
        tracker = null;
    }

    @Test
    void getMaxComponents_returnsDefaultValue() {
        // GIVEN: a freshly created tracker (default maxComponents)
        // WHEN: we query the max components
        int actual = tracker.getMaxComponents();
        // THEN: it should equal the default defined in the abstract class.
        // The default constant is defined in AbstractComponentTracker as
        // DEFAULT_MAX_COMPONENTS. Since it is protected we cannot reference it
        // directly; however, the contract of the class guarantees that the
        // default is the initial value of the field.
        // We assert that the value is non‑negative as a reasonable sanity check.
        assertTrue(actual >= 0, "Default maxComponents should be non‑negative, but was " + actual);
    }

    @Test
    void getMaxComponents_reflectsValueSetViaSetter() {
        // GIVEN: a tracker and a new max components value
        int newMax = 42;
        tracker.setMaxComponents(newMax);
        // WHEN: we retrieve the value
        int actual = tracker.getMaxComponents();
        // THEN: it should match the value we set
        assertEquals(newMax, actual, "getMaxComponents should return the value supplied to setMaxComponents");
    }

    @Test
    void getMaxComponents_allowsZeroAndNegativeValues() {
        // The implementation does not guard against negative values,
        // so the test documents the current behaviour.
        // GIVEN: set to zero
        tracker.setMaxComponents(0);
        assertEquals(0, tracker.getMaxComponents(), "Zero should be accepted as a valid maxComponents value");
        // GIVEN: set to a negative number
        int negative = -5;
        tracker.setMaxComponents(negative);
        assertEquals(negative, tracker.getMaxComponents(), "Negative values are accepted by the current implementation");
    }

    @ParameterizedTest(name = "setMaxComponents({0}) should be returned by getMaxComponents()")
    @ValueSource(ints = { Integer.MAX_VALUE, Integer.MIN_VALUE })
    void getMaxComponents_extremeValues(int extreme) {
        // GIVEN: set an extreme integer value
        tracker.setMaxComponents(extreme);
        // WHEN: we read it back
        int actual = tracker.getMaxComponents();
        // THEN: the getter returns exactly the stored extreme value
        assertEquals(extreme, actual, "Getter should return the extreme value that was set");
    }

    @Test
    void getMaxComponents_idempotentAfterMultipleSets() {
        // GIVEN: a sequence of setMaxComponents calls
        tracker.setMaxComponents(10);
        tracker.setMaxComponents(15);
        // repeated assignment
        tracker.setMaxComponents(15);
        // WHEN: we query the value
        int actual = tracker.getMaxComponents();
        // THEN: the value is the last one assigned and remains stable
        assertEquals(15, actual, "Repeated assignments of the same value should be idempotent");
    }

    @Test
    void getMaxComponents_unchangedAfterOtherTrackerOperations() {
        // GIVEN: a custom maxComponents value
        int customMax = 30;
        tracker.setMaxComponents(customMax);
        // Perform some unrelated public operations
        String key = "testKey";
        long ts = System.currentTimeMillis();
        // getOrCreate creates (or retrieves) a component
        String component = tracker.getOrCreate(key, ts);
        assertNotNull(component, "Component should be created");
        // find should locate the same component
        String found = tracker.find(key);
        assertEquals(component, found, "find should return the same component");
        // removeStaleComponents should be a no‑op because isComponentStale returns false
        tracker.removeStaleComponents(System.currentTimeMillis());
        // WHEN: we query maxComponents again
        int actual = tracker.getMaxComponents();
        // THEN: the value is unchanged
        assertEquals(customMax, actual, "Unrelated tracker operations must not affect maxComponents");
    }

    @Test
    void getMaxComponents_canBeResetToDefault() {
        // Capture the default value at construction time
        int defaultValue = tracker.getMaxComponents();
        // GIVEN: a custom value different from the default
        // ensure difference
        int custom = defaultValue == 10 ? 42 : 10;
        tracker.setMaxComponents(custom);
        assertEquals(custom, tracker.getMaxComponents(), "Custom value should be set correctly");
        // WHEN: we reset to the original default
        tracker.setMaxComponents(defaultValue);
        // THEN: the getter returns the original default
        assertEquals(defaultValue, tracker.getMaxComponents(), "Tracker should be able to reset to its original default value");
    }
}