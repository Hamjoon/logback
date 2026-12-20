package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setCheckIncrement_Test {

    /**
     * Instance under test
     */
    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy for each test to avoid state leakage
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in large test suites
        policy = null;
    }

    @Test
    void setCheckIncrement_assignsProvidedDuration() {
        // given
        // 5 seconds
        Duration duration = new Duration(5_000L);
        // when
        policy.setCheckIncrement(duration);
        // then
        assertSame(duration, policy.getCheckIncrement(), "The checkIncrement field should be set to the provided Duration instance");
    }

    @Test
    void setCheckIncrement_allowsNullValue() {
        // given
        // set a non‑null value first
        policy.setCheckIncrement(new Duration(1_000L));
        // when
        policy.setCheckIncrement(null);
        // then
        assertNull(policy.getCheckIncrement(), "Setting a null Duration should result in a null checkIncrement");
    }

    /**
     * Parameterized test covering a range of {@link Duration} values:
     * <ul>
     *   <li>Positive duration (5 seconds)</li>
     *   <li>Negative duration (‑10 seconds)</li>
     *   <li>Zero duration (0 seconds)</li>
     * </ul>
     *
     * <p>The test confirms that the method accepts these values without
     * validation and stores them unchanged.</p>
     */
    @ParameterizedTest(name = "[{index}] setCheckIncrement({0})")
    @CsvSource({ // ISO‑8601 duration string, expected milliseconds
    "'PT5S',   5000", "'PT-10S', -10000", "'PT0S',      0" })
    void setCheckIncrement_variousDurations(String isoDuration, long expectedMillis) {
        // given – construct a Duration instance from the expected milliseconds
        Duration duration = new Duration(expectedMillis);
        // when
        policy.setCheckIncrement(duration);
        // then
        Duration actual = policy.getCheckIncrement();
        assertNotNull(actual, "getCheckIncrement() should not return null for non‑null input");
        assertEquals(duration, actual, () -> String.format("Duration set (%s) should be retrieved unchanged", isoDuration));
        assertEquals(expectedMillis, actual.getMilliseconds(), "The stored Duration should have the correct millisecond value");
    }
}