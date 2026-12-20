package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link FixedWindowRollingPolicy#setMaxIndex(int)} and
 * {@link FixedWindowRollingPolicy#getMaxIndex()}.
 *
 * The tests focus solely on the getter/setter behaviour and do not depend on
 * the full rolling implementation.
 */
@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_setMaxIndex_Test {

    /** Instance under test. */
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

    /** Provides a wide range of integer values for the parameterised test. */
    private static Stream<Arguments> provideMaxIndexValues() {
        return Stream.of(
                Arguments.of(5),                     // typical positive
                Arguments.of(0),                     // zero
                Arguments.of(-1),                    // negative
                Arguments.of(Integer.MAX_VALUE),     // int max
                Arguments.of(Integer.MIN_VALUE),     // int min
                Arguments.of(123_456_789),           // large positive
                Arguments.of(2_147_483_646),           // one less than MAX
                Arguments.of(-123_456_789)            // large negative
        );
    }

    /** Helper that configures a minimal, valid file name pattern required by {@link FixedWindowRollingPolicy#start()}. */
    private void configureDummyFileNamePattern() {
        // The pattern must contain the %i token used by FixedWindowRollingPolicy.
        policy.setFileNamePattern("log-%i.txt");
    }

    @Test
    @DisplayName("setMaxIndex should store the provided value and be observable via getMaxIndex")
    void setMaxIndexStoresValue() {
        int expected = 15;
        policy.setMaxIndex(expected);
        assertEquals(expected, policy.getMaxIndex(),
                "The maxIndex field should reflect the value passed to setMaxIndex");
    }

    @Test
    @DisplayName("setMaxIndex should allow zero and negative values (no validation in current implementation)")
    void setMaxIndexAcceptsZeroAndNegative() {
        int[] edgeValues = {0, -1, -42};
        for (int value : edgeValues) {
            policy.setMaxIndex(value);
            assertEquals(value, policy.getMaxIndex(),
                    "setMaxIndex should store edge value " + value + " without alteration");
        }
    }

    @ParameterizedTest(name = "setMaxIndex({0}) → getMaxIndex() returns {0}")
    @MethodSource("provideMaxIndexValues")
    @DisplayName("setMaxIndex stores a wide range of integer values")
    void setMaxIndexVariousValues(int input) {
        policy.setMaxIndex(input);
        assertEquals(input, policy.getMaxIndex(),
                "maxIndex should be stored exactly as supplied");
    }

    @Test
    @DisplayName("Multiple assignments to maxIndex overwrite previous value")
    void setMaxIndexMultipleAssignments() {
        policy.setMaxIndex(3);
        assertEquals(3, policy.getMaxIndex(), "First assignment should be stored");
        policy.setMaxIndex(7);
        assertEquals(7, policy.getMaxIndex(), "Second assignment should replace the first one");
    }

    @Test
    @DisplayName("setMaxIndex before start() retains its value after start()")
    void setMaxIndexBeforeStart() {
        policy.setMaxIndex(12);
        configureDummyFileNamePattern();
        policy.start();
        assertEquals(12, policy.getMaxIndex(),
                "Value set before start() must remain unchanged after start()");
    }

    @Test
    @DisplayName("setMaxIndex after start() works correctly")
    void setMaxIndexAfterStart() {
        configureDummyFileNamePattern();
        policy.start();
        policy.setMaxIndex(20);
        assertEquals(20, policy.getMaxIndex(),
                "Value set after start() must be stored correctly");
    }

    @Test
    @DisplayName("setMaxIndex works even when minIndex is greater")
    void setMaxIndexWithMinGreater() {
        policy.setMinIndex(10);   // set a higher minIndex first
        policy.setMaxIndex(5);    // now set maxIndex to a lower value
        assertEquals(5, policy.getMaxIndex(),
                "maxIndex should be stored as‑is even if minIndex > maxIndex");
    }
}