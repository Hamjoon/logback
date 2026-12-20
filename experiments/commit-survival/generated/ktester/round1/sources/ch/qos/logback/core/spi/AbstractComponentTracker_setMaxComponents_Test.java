package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_setMaxComponents_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For testing we just return the key itself.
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
        // Create a fresh tracker instance before each test to avoid state leakage.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance – helps the garbage collector and
        // makes the intent of the test clear.
        tracker = null;
    }

    /**
     * Supplies arguments for {@link #setMaxComponents_singleCall_updatesState(int)}.
     * The values correspond exactly to the JSON test cases for single invocations.
     */
    private static Stream<Arguments> singleCallArguments() {
        return Stream.of(// normal positive value
        Arguments.of(5), // zero
        Arguments.of(0), // negative -1
        Arguments.of(-1), // 2147483647
        Arguments.of(Integer.MAX_VALUE), // smallest positive
        Arguments.of(1), // other negative
        Arguments.of(-100), // -2147483648
        Arguments.of(Integer.MIN_VALUE), // 2147483646
        Arguments.of(Integer.MAX_VALUE - 1));
    }

    @Test
    void setMaxComponents_updatesInternalState() {
        // given
        int newMax = 42;
        // when
        tracker.setMaxComponents(newMax);
        // then
        assertEquals(newMax, tracker.getMaxComponents(), "The maxComponents field should be updated by setMaxComponents");
    }

    @Test
    void setMaxComponents_allowsZeroAndNegativeValues() {
        // given
        int[] edgeValues = { 0, -1, -100 };
        for (int val : edgeValues) {
            // when
            tracker.setMaxComponents(val);
            // then
            assertEquals(val, tracker.getMaxComponents(), "setMaxComponents should store the provided value even if it is zero or negative");
        }
    }

    /**
     * Parameterized test that covers all single‑call scenarios described in the
     * JSON test cases. Each argument consists of the value passed to
     * {@code setMaxComponents} and the expected result from {@code getMaxComponents}.
     */
    @ParameterizedTest(name = "[{index}] setMaxComponents({0}) → getMaxComponents() = {0}")
    @MethodSource("singleCallArguments")
    void setMaxComponents_singleCall_updatesState(int maxComponents) {
        // when
        tracker.setMaxComponents(maxComponents);
        // then
        assertEquals(maxComponents, tracker.getMaxComponents(), "setMaxComponents should store the provided value unchanged");
    }

    /**
     * Tests that multiple successive calls to {@code setMaxComponents}
     * overwrite the previous value and the last supplied value is reflected.
     */
    @Test
    void setMaxComponents_multipleCalls_lastValueWins() {
        // first call
        tracker.setMaxComponents(10);
        assertEquals(10, tracker.getMaxComponents(), "After first call getMaxComponents should return 10");
        // second call overwrites the first
        tracker.setMaxComponents(20);
        assertEquals(20, tracker.getMaxComponents(), "After second call getMaxComponents should return 20");
        // third call with zero overwrites a positive value
        tracker.setMaxComponents(0);
        assertEquals(0, tracker.getMaxComponents(), "After setting to zero the stored value should be 0");
        // fourth call with a negative value overwrites zero
        tracker.setMaxComponents(-5);
        assertEquals(-5, tracker.getMaxComponents(), "Negative values should also overwrite the previous setting");
    }
}
