package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_setDelay_Test {

    private DelayingListAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new DelayingListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference; not strictly required but keeps the test tidy.
        appender = null;
    }

    /**
     * Supplies the arguments for {@link #testSetDelayVariousValues(int, String)}.
     *
     * The data mirrors the JSON test cases supplied in the task description.
     */
    private static Stream<Arguments> provideSetDelayCases() {
        return Stream.of(arguments(100, "Typical positive delay value"), arguments(0, "Zero delay"), arguments(-5, "Negative delay value"), arguments(Integer.MAX_VALUE, "Maximum int value"), arguments(Integer.MIN_VALUE, "Minimum int value"), arguments(10, "First call sets delay to 10"), arguments(20, "Second call after a previous set (fresh instance)"));
    }

    @Test
    @DisplayName("Default delay should be 1")
    void testDefaultDelay() {
        // given – a freshly constructed appender (handled in @BeforeEach)
        // when – we inspect the delay field
        int actualDelay = appender.delay;
        // then – it should match the default value defined in the class
        assertEquals(1, actualDelay, "The default delay should be 1 millisecond");
    }

    @Test
    @DisplayName("setDelay should update the delay field")
    void testSetDelayUpdatesField() {
        // given
        int newDelay = 250;
        // when
        appender.setDelay(newDelay);
        // then
        assertEquals(newDelay, appender.delay, "setDelay should store the provided value in the delay field");
    }

    @Test
    @DisplayName("setDelay should accept zero and negative values")
    void testSetDelayWithZeroAndNegative() {
        // given
        int[] testValues = { 0, -10, -1 };
        for (int value : testValues) {
            // when
            appender.setDelay(value);
            // then
            assertEquals(value, appender.delay, "setDelay should allow setting delay to " + value);
        }
    }

    /**
     * Parameterized test that iterates over the exhaustive set of JSON‑defined
     * cases.  For each input value we verify:
     * <ul>
     *   <li>the {@code delay} field equals the supplied value,</li>
     *   <li>the {@code interrupted} flag stays {@code false} (no side‑effects).</li>
     * </ul>
     *
     * @param ms          the delay value passed to {@code setDelay}
     * @param description a short description used as the test's display name
     */
    @ParameterizedTest(name = "{index} ⇒ setDelay({0}) – {1}")
    @MethodSource("provideSetDelayCases")
    @DisplayName("setDelay – various boundary and typical values")
    void testSetDelayVariousValues(int ms, String description) {
        // when
        appender.setDelay(ms);
        // then
        assertEquals(ms, appender.delay, () -> "Delay field should be set to the supplied value: " + ms);
        assertFalse(appender.interrupted, () -> "Interrupted flag must remain false after setDelay(" + ms + ")");
    }

    @Test
    @DisplayName("Subsequent setDelay calls overwrite previous value")
    void testSetDelayOverwrite() {
        // first call
        appender.setDelay(10);
        assertEquals(10, appender.delay, "First setDelay should store 10");
        // second call – should replace the previous value
        appender.setDelay(20);
        assertEquals(20, appender.delay, "Second setDelay should overwrite with 20");
        assertFalse(appender.interrupted, "Interrupted flag must stay false after overwriting");
    }
}
