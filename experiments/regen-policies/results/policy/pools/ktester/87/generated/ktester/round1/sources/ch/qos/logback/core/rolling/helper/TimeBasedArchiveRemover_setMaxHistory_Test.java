package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_setMaxHistory_Test {

    // -----------------------------------------------------------------------
    @Mock
    FileNamePattern fileNamePatternMock;

    @Mock
    RollingCalendar rollingCalendarMock;

    // -----------------------------------------------------------------------
    private TimeBasedArchiveRemover remover;

    // Added mock for the DateTokenConverter that the remover expects
    @Mock
    DateTokenConverter dateTokenConverterMock;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the FileNamePattern so that it returns a non‑null DateTokenConverter.
        // The actual pattern string is irrelevant for the maxHistory tests; we just
        // need a non‑null value to avoid NPE in TimeBasedArchiveRemover.computeParentCleaningFlag().
//         when(fileNamePatternMock.getDateTokenConverter()).thenReturn(dateTokenConverterMock);
        when(dateTokenConverterMock.getDatePattern()).thenReturn("yyyy-MM-dd");
        // The constructor only stores the provided objects, no side‑effects.
        remover = new TimeBasedArchiveRemover(fileNamePatternMock, rollingCalendarMock);
    }

    // -----------------------------------------------------------------------
    private static Field getMaxHistoryField() throws NoSuchFieldException {
        Field field = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        field.setAccessible(true);
        return field;
    }

    private static Stream<Arguments> basicProvider() {
        return Stream.of(Arguments.of(5, "Verify that a typical positive value updates the internal maxHistory field."), Arguments.of(0, "Zero is a valid value; ensure the field is set to zero without error."), Arguments.of(-1, "Negative values (including CoreConstants.UNBOUNDED_HISTORY) should be stored as‑is; the method does not validate the range."), Arguments.of(Integer.MAX_VALUE, "Edge case: the maximum int value should be accepted and stored correctly."));
    }

    private static Stream<Arguments> repeatedProvider() {
        return Stream.of(Arguments.of(3, 7, "Calling setMaxHistory twice should overwrite the previous value; the final stored value must be the one from the last call."), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "The method should accept the minimum int value without validation, storing it exactly as provided."), Arguments.of(10, -1, "Setting a positive value first and then CoreConstants.UNBOUNDED_HISTORY (-1) should replace the earlier value with -1."));
    }

    /**
     * Verify that the default value of {@code maxHistory} is
     * {@link CoreConstants#UNBOUNDED_HISTORY} and that the setter updates the
     * internal field.
     */
    @Test
    void setMaxHistoryShouldUpdateInternalField() throws Exception {
        // Obtain the private field via reflection
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        // Check the default value before any call
        int defaultValue = (int) maxHistoryField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, defaultValue, "Default maxHistory should be UNBOUNDED_HISTORY");
        // Invoke the method under test
        int newValue = 7;
        remover.setMaxHistory(newValue);
        // The field should reflect the new value
        int afterSetValue = (int) maxHistoryField.get(remover);
        assertEquals(newValue, afterSetValue, "maxHistory should be updated to the value passed to setMaxHistory");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] maxHistory={0} → expect field = {0}")
    @MethodSource("basicProvider")
    void setMaxHistoryBasicFunctionality(int maxHistoryValue, String description) throws Exception {
        // GIVEN – the private field is accessible
        Field maxHistoryField = getMaxHistoryField();
        // WHEN – invoke the setter with the supplied value
        remover.setMaxHistory(maxHistoryValue);
        // THEN – the internal field must equal the value passed
        int actual = (int) maxHistoryField.get(remover);
        assertEquals(maxHistoryValue, actual, () -> "Failed basic case: " + description);
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] first={0}, second={1} → expect field = {1}")
    @MethodSource("repeatedProvider")
    void setMaxHistoryRepeatedInvocations(int firstValue, int secondValue, String description) throws Exception {
        // GIVEN – obtain the private field
        Field maxHistoryField = getMaxHistoryField();
        // WHEN – first invocation
        remover.setMaxHistory(firstValue);
        // AND – second invocation
        remover.setMaxHistory(secondValue);
        // THEN – the field must reflect the value from the second call
        int actual = (int) maxHistoryField.get(remover);
        assertEquals(secondValue, actual, () -> "Failed repeated case: " + description);
    }
}