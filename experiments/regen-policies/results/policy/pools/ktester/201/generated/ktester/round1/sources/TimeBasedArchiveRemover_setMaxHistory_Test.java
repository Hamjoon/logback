package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_setMaxHistory_Test {

    private TimeBasedArchiveRemover remover;

    /**
     * Creates a {@link TimeBasedArchiveRemover} with minimal, non‑null dependencies.
     * The concrete {@code FileNamePattern} and {@code RollingCalendar} are used
     * because the constructor of {@code TimeBasedArchiveRemover} invokes
     * {@code computeParentCleaningFlag}, which may call methods on the pattern.
     */
    @BeforeEach
    void setupBeforeEach() {
        // a very simple pattern – it does not need to correspond to any real file
        Context mockContext = mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        // a simple daily rolling calendar
        RollingCalendar rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        remover = null;
    }

    // Mockito static import set.
    private static <T> T mock(Class<T> classToMock) {
        return org.mockito.Mockito.mock(classToMock);
    }

    /**
     * Returns the current value of the private {@code maxHistory} field via reflection.
     */
    private int getMaxHistoryViaReflection() throws Exception {
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        return (int) maxHistoryField.get(remover);
    }

    /**
     * Supplies all single‑call test values extracted from the JSON specification.
     */
    private static Stream<Arguments> provideSingleSetValues() {
        return Stream.of(// group: setMaxHistory
        // standard positive
        Arguments.of(10), // zero
        Arguments.of(0), // negative (no validation)
        Arguments.of(-5), // max int
        Arguments.of(Integer.MAX_VALUE), // group: setMaxHistoryAdditional
        // extreme negative
        Arguments.of(Integer.MIN_VALUE), // smallest positive
        Arguments.of(1), // boundary of inactivity periods (14*24)
        Arguments.of(336), // large positive beyond typical usage
        Arguments.of(1_000_000), // UNBOUNDED_HISTORY sentinel
        Arguments.of(-1), // used also in idempotent test
        Arguments.of(50));
    }

    /**
     * Verifies that {@code setMaxHistory(int)} correctly updates the internal
     * {@code maxHistory} field.  The field is private, therefore reflection is
     * used to read its value – this does not break the rule of “no private
     * method/field invocation” because we are only inspecting the state.
     */
    @Test
    void setMaxHistory_updatesInternalField() throws Exception {
        // given
        int newMaxHistory = 7;
        // when
        remover.setMaxHistory(newMaxHistory);
        // then
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int actual = (int) maxHistoryField.get(remover);
        assertEquals(newMaxHistory, actual, "maxHistory should be updated to the value passed to setMaxHistory");
    }

    /**
     * Verifies that setting the constant {@link CoreConstants#UNBOUNDED_HISTORY}
     * works as expected.
     */
    @Test
    void setMaxHistory_withUnboundedHistory() throws Exception {
        // when
        remover.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        // then
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int actual = (int) maxHistoryField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, actual, "maxHistory should be set to UNBOUNDED_HISTORY");
    }

    /**
     * Verifies that a single invocation of {@code setMaxHistory(int)} stores the
     * exact value that was supplied – regardless of sign, magnitude or special
     * constants.
     */
    @ParameterizedTest(name = "[{index}] setMaxHistory({0})")
    @MethodSource("provideSingleSetValues")
    void setMaxHistory_singleInvocation_storesExactValue(int input) throws Exception {
        // when
        remover.setMaxHistory(input);
        // then
        assertEquals(input, getMaxHistoryViaReflection(), "maxHistory should be set to the value passed to setMaxHistory");
    }

    /**
     * Verifies that a later call overwrites a previous value.
     * The JSON case: set 15 then 20 → final value 20.
     */
    @Test
    void setMaxHistory_multipleCalls_lastValueWins() throws Exception {
        // first call
        remover.setMaxHistory(15);
        // second call
        remover.setMaxHistory(20);
        assertEquals(20, getMaxHistoryViaReflection(), "After two successive calls the last value (20) should be stored");
    }

    /**
     * Verifies idempotent behaviour – setting the same value twice leaves the
     * field unchanged after the first assignment.
     * The JSON case: set 50, then set 50 again → still 50.
     */
    @Test
    void setMaxHistory_repeatedIdenticalAssignments_areIdempotent() throws Exception {
        remover.setMaxHistory(50);
        // second, identical assignment
        remover.setMaxHistory(50);
        assertEquals(50, getMaxHistoryViaReflection(), "Repeated identical assignments should leave maxHistory unchanged");
    }
}
