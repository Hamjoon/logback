package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_setMaxIndex_Test {

    /**
     * Instance under test.
     */
    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites.
        policy = null;
    }

    private static Stream<Arguments> provideMaxIndexValues() {
        return Stream.of(// typical positive
        Arguments.of(5), // zero
        Arguments.of(0), // negative
        Arguments.of(-1), // 2147483647
        Arguments.of(Integer.MAX_VALUE), // -2147483648
        Arguments.of(Integer.MIN_VALUE), // large positive
        Arguments.of(123_456_789), // one less than MAX
        Arguments.of(2_147_483_646), // large negative
        Arguments.of(-123_456_789));
    }

    @Test
    @DisplayName("setMaxIndex should store the provided value and be observable via getMaxIndex")
    void setMaxIndexStoresValue() {
        // given
        int expected = 15;
        // when
        policy.setMaxIndex(expected);
        // then
        assertEquals(expected, policy.getMaxIndex(), "The maxIndex field should reflect the value passed to setMaxIndex");
    }

    @Test
    @DisplayName("setMaxIndex should allow zero and negative values (no validation in current implementation)")
    void setMaxIndexAcceptsZeroAndNegative() {
        // given
        int[] edgeValues = { 0, -1, -42 };
        for (int value : edgeValues) {
            // when
            policy.setMaxIndex(value);
            // then
            assertEquals(value, policy.getMaxIndex(), "setMaxIndex should store edge value " + value + " without alteration");
        }
    }

    /**
     * Parameterized test that covers the exhaustive list of values described in
     * the JSON test specification (typical, extreme int limits and large numbers).
     */
    @ParameterizedTest(name = "setMaxIndex({0}) → getMaxIndex() returns {0}")
    @MethodSource("provideMaxIndexValues")
    @DisplayName("setMaxIndex stores a wide range of integer values")
    void setMaxIndexVariousValues(int input) {
        // when
        policy.setMaxIndex(input);
        // then
        assertEquals(input, policy.getMaxIndex(), "maxIndex should be stored exactly as supplied");
    }

    /**
     * Ensures that subsequent calls overwrite the previous value.
     */
    @Test
    @DisplayName("Multiple assignments to maxIndex overwrite previous value")
    void setMaxIndexMultipleAssignments() {
        // first assignment
        policy.setMaxIndex(3);
        assertEquals(3, policy.getMaxIndex(), "First assignment should be stored");
        // second assignment
        policy.setMaxIndex(7);
        assertEquals(7, policy.getMaxIndex(), "Second assignment should replace the first one");
    }

    /**
     * Verifies that calling {@code start()} does not modify the value set via
     * {@code setMaxIndex()}, regardless of whether the setter is invoked
     * before or after {@code start()}.
     */
    @Test
    @DisplayName("setMaxIndex before start() retains its value after start()")
    void setMaxIndexBeforeStart() {
        policy.setMaxIndex(12);
        // start may perform internal initialisation
        policy.start();
        assertEquals(12, policy.getMaxIndex(), "Value set before start() must remain unchanged after start()");
    }

    @Test
    @DisplayName("setMaxIndex after start() works correctly")
    void setMaxIndexAfterStart() {
        // initialise first
        policy.start();
        policy.setMaxIndex(20);
        assertEquals(20, policy.getMaxIndex(), "Value set after start() must be stored correctly");
    }

    /**
     * The class does not enforce any relationship between {@code minIndex}
     * and {@code maxIndex}. This test confirms that {@code maxIndex} is stored
     * unchanged even when {@code minIndex} is larger.
     */
    @Test
    @DisplayName("setMaxIndex works even when minIndex is greater")
    void setMaxIndexWithMinGreater() {
        // set a higher minIndex first
        policy.setMinIndex(10);
        // now set maxIndex to a lower value
        policy.setMaxIndex(5);
        assertEquals(5, policy.getMaxIndex(), "maxIndex should be stored as‑is even if minIndex > maxIndex");
    }
}
