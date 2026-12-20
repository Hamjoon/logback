package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.stream.Stream;

class AbstractComponentTracker_setMaxComponents_Test {

    private TestStringComponentTracker tracker;

    /**
     * Simple concrete tracker used only for testing the setter.
     */
    private static class TestStringComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of the test the component can be the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker for each test to avoid cross‑test interference.
        tracker = new TestStringComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the GC in long test suites.
        tracker = null;
    }

    /**
     * Supplies the test data for {@link #setMaxComponents_variousScenarios(int, String)}.
     *
     * Each entry corresponds to a case from the supplied JSON:
     * <ul>
     *   <li>typical positive value (10)</li>
     *   <li>zero</li>
     *   <li>negative value (-5)</li>
     *   <li>maximum int value (Integer.MAX_VALUE)</li>
     *   <li>idempotent overwrite with the same value (10)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> setMaxComponentsProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(10, "typical positive value"), org.junit.jupiter.params.provider.Arguments.of(0, "zero – edge case where no components are allowed"), org.junit.jupiter.params.provider.Arguments.of(-5, "negative value – no validation performed"), org.junit.jupiter.params.provider.Arguments.of(Integer.MAX_VALUE, "maximum int value – ensure field can hold extreme values"), org.junit.jupiter.params.provider.Arguments.of(10, "idempotent overwrite with the same value"));
    }

    /**
     * Helper that uses reflection to read a (possibly non‑public) field from the tracker.
     *
     * @param target the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void setMaxComponents_updatesInternalState() {
        // Given – a tracker with the default max components
        int defaultMax = tracker.getMaxComponents();
        // When – we change the max components
        int newMax = defaultMax + 5;
        tracker.setMaxComponents(newMax);
        // Then – the getter reflects the new value
        assertEquals(newMax, tracker.getMaxComponents(), "setMaxComponents should update the internal maxComponents field");
    }

    @Test
    void setMaxComponents_allowsZeroAndNegativeValues() {
        // The abstract class does not guard against non‑positive values,
        // so the setter should accept them without throwing.
        // When – set to zero
        tracker.setMaxComponents(0);
        // Then – getter returns zero
        assertEquals(0, tracker.getMaxComponents(), "maxComponents should be set to zero when passed zero");
        // When – set to a negative number
        int negative = -10;
        tracker.setMaxComponents(negative);
        // Then – getter returns the negative number
        assertEquals(negative, tracker.getMaxComponents(), "maxComponents should be set to the negative value passed");
    }

    /**
     * Baseline test – verifies that a newly constructed tracker reports the
     * default {@code maxComponents} value (the value of the internal field before
     * any call to {@code setMaxComponents}).
     */
    @Test
    void baseline_defaultMaxComponents() throws Exception {
        int fieldValue = (int) getField(tracker, "maxComponents");
        assertEquals(fieldValue, tracker.getMaxComponents(), "Initially, getMaxComponents() should return the default field value");
    }

    /**
     * Parameterised test that covers the typical, zero, negative, max‑int and
     * idempotent cases described in the JSON test specification.
     *
     * For each input we also verify that unrelated fields ({@code timeout},
     * {@code liveMap}, {@code lingerersMap}) remain unchanged.
     */
    @ParameterizedTest(name = "[{index}] setMaxComponents({0}) – {1}")
    @MethodSource("setMaxComponentsProvider")
    void setMaxComponents_variousScenarios(int newMax, String description) throws Exception {
        // Capture the state of fields that must stay unchanged.
        long timeoutBefore = tracker.getTimeout();
        int liveMapSizeBefore = tracker.liveMap.size();
        int lingerersMapSizeBefore = tracker.lingerersMap.size();
        // Act: change the max components.
        tracker.setMaxComponents(newMax);
        // Assert: getter reflects the new value.
        assertEquals(newMax, tracker.getMaxComponents(), "setMaxComponents should update the internal maxComponents field");
        // Assert: unrelated fields are untouched.
        assertEquals(timeoutBefore, tracker.getTimeout(), "Timeout must remain unchanged after setMaxComponents");
        assertEquals(liveMapSizeBefore, tracker.liveMap.size(), "liveMap size must remain unchanged after setMaxComponents");
        assertEquals(lingerersMapSizeBefore, tracker.lingerersMap.size(), "lingerersMap size must remain unchanged after setMaxComponents");
    }
}
