package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_setDelay_Test {

    /**
     * Instance under test – a DelayingListAppender for String events.
     */
    private DelayingListAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid cross‑test contamination.
        appender = new DelayingListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger test suites.
        appender = null;
    }

    /**
     * Supplies all single‑value cases from the JSON description:
     * typical positive, zero, negative, Integer.MAX_VALUE, Integer.MIN_VALUE,
     * default value (1), near‑boundary values, and small non‑default values.
     */
    private static Stream<Arguments> provideSingleDelayValues() {
        return Stream.of(// typical positive
        Arguments.of(10), // zero
        Arguments.of(0), // negative
        Arguments.of(-5), // max int
        Arguments.of(Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE), // default (no‑side‑effect)
        Arguments.of(1), // near‑boundary positive
        Arguments.of(Integer.MAX_VALUE - 1), // near‑boundary negative
        Arguments.of(Integer.MIN_VALUE + 1), // small positive non‑default
        Arguments.of(2), // small negative
        Arguments.of(-1));
    }

    private static Stream<Arguments> provideSequentialDelayValues() {
        return Stream.of(// 5 then 15
        Arguments.of(5, 15), // 0 then -10
        Arguments.of(0, -10));
    }

    @Test
    @DisplayName("Default delay should be 1")
    void defaultDelay_isOne() {
        // given – the appender is freshly created in @BeforeEach
        // when – we read the public field directly (no setter called)
        int actualDelay = appender.delay;
        // then – it must match the class‑level default
        assertEquals(1, actualDelay, "The default delay should be 1 millisecond");
    }

    @Test
    @DisplayName("setDelay updates the delay field")
    void setDelay_updatesDelayField() {
        // given
        int newDelay = 250;
        // when
        appender.setDelay(newDelay);
        // then
        assertEquals(newDelay, appender.delay, "setDelay should store the supplied value in the public delay field");
    }

    @Test
    @DisplayName("setDelay accepts zero and negative values")
    void setDelay_allowsZeroAndNegative() {
        // given
        int[] values = { 0, -5, -100 };
        for (int v : values) {
            // when
            appender.setDelay(v);
            // then
            assertEquals(v, appender.delay, "setDelay should store the exact value even if it is zero or negative");
        }
    }

    /**
     * Covers the group "setDelay(int) - delay field assignment" and the
     * near‑boundary, small‑positive/negative groups.
     */
    @ParameterizedTest(name = "[{index}] setDelay({0}) → delay == {0}")
    @MethodSource("provideSingleDelayValues")
    void setDelay_assignsVariousValues(int inputDelay) {
        // when
        appender.setDelay(inputDelay);
        // then
        assertEquals(inputDelay, appender.delay, () -> "Expected delay field to equal the supplied value " + inputDelay);
    }

    /**
     * Verifies that a freshly created appender has the default delay (group
     * "setDelay(int) - initial state verification").
     */
    @Test
    @DisplayName("Initial state verification – delay defaults to 1")
    void initialState_delayIsOne() {
        assertEquals(1, appender.delay, "A newly instantiated DelayingListAppender must have delay == 1");
    }

    /**
     * Tests sequential updates (group "setDelay(int) - sequential updates").
     * The method receives two values; after both calls the field must hold the
     * second value.
     */
    @ParameterizedTest(name = "[{index}] setDelay({0}) then setDelay({1}) → delay == {1}")
    @MethodSource("provideSequentialDelayValues")
    void setDelay_sequentialUpdates(int first, int second) {
        // first assignment
        appender.setDelay(first);
        // second assignment
        appender.setDelay(second);
        // final state must reflect the last call
        assertEquals(second, appender.delay, () -> "After sequential calls, delay should equal the last supplied value " + second);
    }

    /**
     * Ensures that {@code setDelay} does **not** modify the {@code interrupted}
     * flag (group "setDelay(int) - no side‑effect on interrupted flag").
     */
    @Test
    @DisplayName("setDelay does not affect the interrupted flag")
    void setDelay_doesNotTouchInterruptedFlag() {
        // given – manually set the flag to true
        appender.interrupted = true;
        int newDelay = 20;
        // when
        appender.setDelay(newDelay);
        // then – delay updated, interrupted unchanged
        assertAll(() -> assertEquals(newDelay, appender.delay, "Delay should be updated to the supplied value"), () -> assertTrue(appender.interrupted, "Interrupted flag must remain true after setDelay"));
    }
}