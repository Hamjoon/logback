package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimestampAction_validPreconditions_Test {

    @Mock
    SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    Attributes mockAttributes;

    TimestampAction spyAction;

    /**
     * Simple holder for the parameterised test data.
     */
    private static final class TestCase {

        final String description;

        final String keyValue;

        final String datePatternValue;

        final boolean expectedResult;

        // placeholder – not used in the current tests
        final Throwable ignored;

        TestCase(String description, String keyValue, String datePatternValue, boolean expectedResult, Throwable ignored) {
            this.description = description;
            this.keyValue = keyValue;
            this.datePatternValue = datePatternValue;
            this.expectedResult = expectedResult;
            this.ignored = ignored;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it so we can verify protected addError calls
        spyAction = spy(new TimestampAction());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(spyAction, mockAttributes, mockInterpretationContext);
    }

    /**
     * Supplies all normal (non‑exception) cases.
     */
    private static Stream<TestCase> normalCasesProvider() {
        return Stream.of(// Valid Preconditions
        new TestCase("Both required attributes are present and non‑empty", "myKey", "yyyy-MM-dd", true, null), // Invalid – missing/empty key
        new TestCase("Key attribute is null", null, "yyyy-MM-dd", false, null), new TestCase("Key attribute is empty string", "", "yyyy-MM-dd", false, null), new TestCase("Key attribute is whitespace only", "   ", "yyyy-MM-dd", false, null), // Invalid – missing/empty datePattern
        new TestCase("datePattern attribute is null", "myKey", null, false, null), new TestCase("datePattern attribute is empty string", "myKey", "", false, null), new TestCase("datePattern attribute is whitespace only", "myKey", "   ", false, null), // Invalid – both attributes missing / empty
        new TestCase("Both key and datePattern are null", null, null, false, null), new TestCase("Key empty, datePattern whitespace only", "", "   ", false, null));
    }

    @Test
    void validPreconditionsReturnsTrueWhenKeyAndDatePatternPresent() {
        // given
        when(mockAttributes.getValue("key")).thenReturn("myKey");
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // when
        boolean result = spyAction.validPreconditions(mockInterpretationContext, "timestamp", mockAttributes);
        // then
        assertTrue(result, "validPreconditions should return true when both attributes are present");
        verify(spyAction, never()).addError(anyString());
    }

    @Test
    void validPreconditionsReturnsFalseWhenKeyIsMissing() {
        // given
        // missing key
        when(mockAttributes.getValue("key")).thenReturn(null);
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // when
        boolean result = spyAction.validPreconditions(mockInterpretationContext, "timestamp", mockAttributes);
        // then
        assertFalse(result, "validPreconditions should return false when key attribute is missing");
        verify(spyAction).addError(contains("Attribute named [key] cannot be empty"));
        verify(spyAction, never()).addError(contains("datePattern"));
    }

    @Test
    void validPreconditionsReturnsFalseWhenDatePatternIsMissing() {
        // given
        when(mockAttributes.getValue("key")).thenReturn("myKey");
        // missing pattern
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        // when
        boolean result = spyAction.validPreconditions(mockInterpretationContext, "timestamp", mockAttributes);
        // then
        assertFalse(result, "validPreconditions should return false when datePattern attribute is missing");
        verify(spyAction).addError(contains("Attribute named [datePattern] cannot be empty"));
        verify(spyAction, never()).addError(contains("key"));
    }

    @Test
    void validPreconditionsReturnsFalseWhenBothAttributesAreMissing() {
        // given
        when(mockAttributes.getValue("key")).thenReturn("");
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("   ");
        // when
        boolean result = spyAction.validPreconditions(mockInterpretationContext, "timestamp", mockAttributes);
        // then
        assertFalse(result, "validPreconditions should return false when both attributes are empty or blank");
        verify(spyAction).addError(contains("Attribute named [key] cannot be empty"));
        verify(spyAction).addError(contains("Attribute named [datePattern] cannot be empty"));
        // Ensure exactly two error calls
        verify(spyAction, times(2)).addError(anyString());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void validPreconditions_parameterised(TestCase tc) {
        // --------------------------------------------------------------
        // GIVEN – configure the mock Attributes according to the case
        // --------------------------------------------------------------
        when(mockAttributes.getValue("key")).thenReturn(tc.keyValue);
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(tc.datePatternValue);
        // --------------------------------------------------------------
        // WHEN – invoke the method under test
        // --------------------------------------------------------------
        boolean result = spyAction.validPreconditions(mockInterpretationContext, "timestamp", mockAttributes);
        // --------------------------------------------------------------
        // THEN – verify the returned boolean and the recorded errors
        // --------------------------------------------------------------
        assertEquals(tc.expectedResult, result, "Unexpected result for case: " + tc.description);
        boolean keyInvalid = tc.keyValue == null || tc.keyValue.trim().isEmpty();
        boolean datePatternInvalid = tc.datePatternValue == null || tc.datePatternValue.trim().isEmpty();
        int expectedErrorCalls = (keyInvalid ? 1 : 0) + (datePatternInvalid ? 1 : 0);
        if (expectedErrorCalls == 0) {
            verify(spyAction, never()).addError(anyString());
        } else {
            if (keyInvalid) {
                verify(spyAction).addError(contains("Attribute named [key] cannot be empty"));
            } else {
                verify(spyAction, never()).addError(contains("key"));
            }
            if (datePatternInvalid) {
                verify(spyAction).addError(contains("Attribute named [datePattern] cannot be empty"));
            } else {
                verify(spyAction, never()).addError(contains("datePattern"));
            }
            verify(spyAction, times(expectedErrorCalls)).addError(anyString());
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsWhenAttributesIsNull() {
        // GIVEN – attributes is null (mockInterpretationContext is irrelevant)
        Attributes nullAttributes = null;
        // WHEN / THEN – a NullPointerException is expected because the method
        // dereferences the Attributes argument without a null‑check.
        assertThrows(NullPointerException.class, () -> spyAction.validPreconditions(mockInterpretationContext, "timestamp", nullAttributes), "Method should throw NPE when Attributes argument is null");
    }
}
