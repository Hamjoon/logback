package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_getCheckIncrement_Test {

    /**
     * Instance of the class under test.
     */
    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy for each test to avoid state leakage.
        policy = new SizeBasedTriggeringPolicy<>();
    }

    private static Stream<Arguments> edgeDurationProvider() {
        return Stream.of(// zero duration
        Arguments.of(new Duration(0)), // negative duration (allowed by Duration)
        // -3 seconds expressed in milliseconds
        Arguments.of(new Duration(-3_000)));
    }

    @Test
    void getCheckIncrement_returnsNullByDefault() {
        // given: a newly constructed SizeBasedTriggeringPolicy (handled by @BeforeEach)
        // when
        Duration result = policy.getCheckIncrement();
        // then
        assertNull(result, "checkIncrement should be null before it is set");
    }

    @Test
    void getCheckIncrement_returnsValueAfterSet() {
        // given
        Duration expected = new Duration(TimeUnit.MINUTES.toMillis(5));
        policy.setCheckIncrement(expected);
        // when
        Duration actual = policy.getCheckIncrement();
        // then
        assertSame(expected, actual, "Getter should return the same Duration instance that was set");
    }

    /**
     * Verify that setting the field to {@code null} clears the previously stored value.
     */
    @Test
    void setCheckIncrement_nullClearsValue() {
        // given: a non‑null value first
        Duration nonNull = new Duration(TimeUnit.SECONDS.toMillis(3));
        policy.setCheckIncrement(nonNull);
        assertNotNull(policy.getCheckIncrement(), "pre‑condition: value must be set");
        // when: we clear it
        policy.setCheckIncrement(null);
        // then
        assertNull(policy.getCheckIncrement(), "After setCheckIncrement(null) the getter must return null");
    }

    /**
     * Successive updates: first set A, then set B, then clear.
     */
    @Test
    void successiveUpdates_behaveAsExpected() {
        // first update
        Duration first = new Duration(TimeUnit.SECONDS.toMillis(2));
        policy.setCheckIncrement(first);
        assertSame(first, policy.getCheckIncrement(), "First set value should be returned");
        // second update (different instance)
        Duration second = new Duration(TimeUnit.MINUTES.toMillis(5));
        policy.setCheckIncrement(second);
        assertSame(second, policy.getCheckIncrement(), "Second set value should overwrite the first");
        // clear
        policy.setCheckIncrement(null);
        assertNull(policy.getCheckIncrement(), "Clearing after updates should yield null");
    }

    /**
     * Parameterized test for edge‑case durations (zero and negative).
     */
    @ParameterizedTest(name = "[{index}] setCheckIncrement({0}) → getCheckIncrement() returns same instance")
    @MethodSource("edgeDurationProvider")
    void edgeDurations_areStoredUnchanged(Duration edgeDuration) {
        // given
        policy.setCheckIncrement(edgeDuration);
        // when
        Duration actual = policy.getCheckIncrement();
        // then
        assertSame(edgeDuration, actual, "Edge case Duration (" + edgeDuration.getMilliseconds() + " ms) must be stored unchanged");
    }

    /**
     * Verify that the getter returns the exact same reference that was supplied to the setter.
     * This test is separate from the generic “returnsValueAfterSet” test to emphasise reference equality.
     */
    @Test
    void getCheckIncrement_returnsSameReference_asSet() {
        // given
        Duration duration = new Duration(TimeUnit.MINUTES.toMillis(10));
        policy.setCheckIncrement(duration);
        // when
        Duration returned = policy.getCheckIncrement();
        // then
        assertSame(duration, returned, "The Duration returned by getCheckIncrement() must be the very same instance that was set");
    }
}
