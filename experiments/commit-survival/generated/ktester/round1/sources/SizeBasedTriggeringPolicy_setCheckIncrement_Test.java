package ch.qos.logback.core.rolling;

import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.core.util.Duration;

/**
 * Unit tests for {@link SizeBasedTriggeringPolicy#setCheckIncrement(Duration)}.
 */
@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setCheckIncrement_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – not strictly required but makes the intent clear.
        policy = null;
    }

    /**
     * Provides a mixture of {@code null}, positive, zero and negative durations.
     * The {@link Duration} constructor expects a value in milliseconds.
     */
    private static Stream<Arguments> provideDurations() {
        return Stream.of(
                // null case
                Arguments.of(null, null),
                // positive duration: 10 seconds -> 10_000 ms
                Arguments.of(new Duration(10_000L), new Duration(10_000L)),
                // zero duration: 0 ms
                Arguments.of(new Duration(0L), new Duration(0L)),
                // negative duration: -5 seconds -> -5_000 ms
                Arguments.of(new Duration(-5_000L), new Duration(-5_000L))
        );
    }

    @Test
    void setCheckIncrement_assignsProvidedDuration() {
        // given
        Duration expected = new Duration(5_000L); // 5 seconds
        // when
        policy.setCheckIncrement(expected);
        // then
        assertSame(expected, policy.getCheckIncrement(),
                "The checkIncrement field should return the exact Duration instance that was set.");
    }

    @Test
    void setCheckIncrement_allowsNullValue() {
        // given
        Duration nullDuration = null;
        // when
        policy.setCheckIncrement(nullDuration);
        // then
        assertNull(policy.getCheckIncrement(),
                "The checkIncrement field should be null after setting a null value.");
    }

    @ParameterizedTest(name = "[{index}] setCheckIncrement({0}) → getCheckIncrement() = {1}")
    @MethodSource("provideDurations")
    void setCheckIncrement_variousValues(Duration input, Duration expected) {
        // when
        policy.setCheckIncrement(input);
        // then
        if (expected == null) {
            assertNull(policy.getCheckIncrement(),
                    "Expected null after setting a null Duration.");
        } else {
            assertEquals(expected, policy.getCheckIncrement(),
                    "The getter should return a Duration equal to the one that was set.");
        }
    }

    @Test
    void setCheckIncrement_secondCallOverridesFirst() {
        // first call – 1 minute (60_000 ms)
        Duration first = new Duration(60_000L);
        policy.setCheckIncrement(first);
        assertEquals(first, policy.getCheckIncrement(),
                "After the first call the getter should return the first Duration.");

        // second call – 2 minutes (120_000 ms)
        Duration second = new Duration(120_000L);
        policy.setCheckIncrement(second);
        // the last value must win
        assertEquals(second, policy.getCheckIncrement(),
                "After the second call the getter should return the second Duration, overriding the first.");
    }
}