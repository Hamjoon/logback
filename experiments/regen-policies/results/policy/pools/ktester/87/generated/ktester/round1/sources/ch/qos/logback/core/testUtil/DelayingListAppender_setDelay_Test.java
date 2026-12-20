package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_setDelay_Test {

    private DelayingListAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test
        appender = new DelayingListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance after each test
        appender = null;
    }

    /**
     * Supplies the test data extracted from the provided JSON specification.
     *
     * @return a stream of arguments: {@code ms} and a human‑readable description
     */
    private static Stream<Arguments> provideDelayValues() {
        return Stream.of(arguments(100, "Typical positive delay"), arguments(0, "Zero delay"), arguments(-50, "Negative delay"), arguments(Integer.MAX_VALUE, "Maximum int value"), arguments(Integer.MIN_VALUE, "Minimum int value"), arguments(1, "Default delay (no change)"));
    }

    @Test
    void setDelay_ShouldUpdateDelayField() {
        // given: default delay is 1 (as defined in the class)
        assertEquals(1, appender.delay, "Initial delay should be 1");
        // when: we set a new delay value
        int newDelay = 500;
        appender.setDelay(newDelay);
        // then: the public field `delay` reflects the new value
        assertEquals(newDelay, appender.delay, "Delay should be updated to the new value");
    }

    @Test
    void setDelay_WithNegativeValue_ShouldStoreNegativeDelay() {
        // given: a negative delay value
        int negativeDelay = -10;
        // when: we set the negative delay
        appender.setDelay(negativeDelay);
        // then: the delay field holds the negative value (no validation in the method)
        assertEquals(negativeDelay, appender.delay, "Delay should accept and store negative values as there is no validation");
    }

    @Test
    void setDelay_ShouldNotAffectInterruptedFlag() {
        // given: interrupted flag is false by default
        assertFalse(appender.interrupted, "Interrupted flag should be false initially");
        // when: we change the delay
        appender.setDelay(200);
        // then: the interrupted flag remains unchanged
        assertFalse(appender.interrupted, "Interrupted flag should remain unchanged after setDelay");
    }

    /**
     * Parameterized test that iterates over the various {@code ms} values defined
     * in the JSON test case specification.
     *
     * <p>
     * For each input value we verify two things:
     * <ul>
     *   <li>The public {@code delay} field reflects the value passed to {@code setDelay}.</li>
     *   <li>The {@code interrupted} flag remains {@code false} (its default state).</li>
     * </ul>
     * </p>
     *
     * @param ms          the delay value supplied to {@code setDelay}
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] setDelay({0}) – {1}")
    @MethodSource("provideDelayValues")
    void setDelay_VariousValues_ShouldUpdateDelayAndNotAffectInterrupted(int ms, String description) {
        // given: a fresh appender with default state
        assertEquals(1, appender.delay, "Pre‑condition: default delay should be 1");
        assertFalse(appender.interrupted, "Pre‑condition: interrupted flag should be false");
        // when: setDelay is invoked with the test value
        appender.setDelay(ms);
        // then: the delay field matches the supplied value
        assertEquals(ms, appender.delay, () -> "Delay field should be updated to the supplied value: " + ms);
        // and: the interrupted flag is untouched
        assertFalse(appender.interrupted, "Interrupted flag must remain false after setDelay");
    }
}