package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimestampAction_validPreconditions_Test {

    private TimestampAction action;

    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * Container for a single test case.
     */
    private static final class PreconditionTestCase {

        // value returned for the "key" attribute (may be null)
        final String key;

        // value returned for the "datePattern" attribute (may be null)
        final String datePattern;

        // true → pass a null Attributes reference
        final boolean attributesNull;

        // expected return value of validPreconditions()
        final boolean expectedResult;

        // substrings that must appear in the error messages
        final List<String> expectedErrorSubstrings;

        // human‑readable description (used as test display name)
        final String description;

        PreconditionTestCase(String key, String datePattern, boolean attributesNull, boolean expectedResult, List<String> expectedErrorSubstrings, String description) {
            this.key = key;
            this.datePattern = datePattern;
            this.attributesNull = attributesNull;
            this.expectedResult = expectedResult;
            this.expectedErrorSubstrings = expectedErrorSubstrings;
            this.description = description;
        }

        @Override
        public String toString() {
            // JUnit displays this in the test report.
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh interpretation context for each test.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Spy the action so we can verify calls to the protected addError method.
        action = spy(new TimestampAction());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks/spy after each test to avoid cross‑test interference.
        Mockito.reset(mockContext, mockInterpreter, action);
    }

    /**
     * Supplies all normal test cases (including whitespace handling, null name,
     * very long strings, etc.).
     */
    private static Stream<Arguments> validPreconditionsProvider() {
        return Stream.of(// Both attributes present and non‑empty → success
        Arguments.of(new PreconditionTestCase("myKey", "yyyy-MM-dd", false, true, Collections.emptyList(), "Both required attributes are present and non‑empty")), // Missing key → failure, key error only
        Arguments.of(new PreconditionTestCase(null, "yyyy-MM-dd", false, false, List.of("Attribute named [key] cannot be empty"), "Missing key attribute (null)")), // Missing datePattern → failure, datePattern error only
        Arguments.of(new PreconditionTestCase("myKey", null, false, false, List.of("Attribute named [datePattern] cannot be empty"), "Missing datePattern attribute (null)")), // Both attributes empty strings → two errors
        Arguments.of(new PreconditionTestCase("", "", false, false, List.of("Attribute named [key] cannot be empty", "Attribute named [datePattern] cannot be empty"), "Both attributes empty strings")), // Both attributes null → two errors
        Arguments.of(new PreconditionTestCase(null, null, false, false, List.of("Attribute named [key] cannot be empty", "Attribute named [datePattern] cannot be empty"), "Both attributes null")), // Key valid, datePattern empty → datePattern error only
        Arguments.of(new PreconditionTestCase("myKey", "", false, false, List.of("Attribute named [datePattern] cannot be empty"), "Key present, datePattern empty string")), // Key empty, datePattern valid → key error only
        Arguments.of(new PreconditionTestCase("", "yyyy-MM-dd", false, false, List.of("Attribute named [key] cannot be empty"), "Key empty string, datePattern present")), // Whitespace around values → still valid
        Arguments.of(new PreconditionTestCase("  myKey  ", "yyyy-MM-dd", false, true, Collections.emptyList(), "Key with surrounding whitespace")), // Whitespace in datePattern → still valid
        Arguments.of(new PreconditionTestCase("myKey", "  yyyy-MM-dd  ", false, true, Collections.emptyList(), "datePattern with surrounding whitespace")), // Null name argument (not used inside the method) → still valid
        Arguments.of(new PreconditionTestCase("myKey", "yyyy-MM-dd", false, true, Collections.emptyList(), "Null name argument")), // Very long but non‑empty datePattern → still valid
        Arguments.of(new PreconditionTestCase("myKey", generateLongString(10_000), false, true, Collections.emptyList(), "Extremely long datePattern string")));
    }

    /**
     * Helper to create a long dummy string for the stress‑test case.
     */
    private static String generateLongString(int length) {
        char[] chars = new char[length];
        Arrays.fill(chars, 'a');
        return new String(chars);
    }

    @Test
    void validPreconditions_whenBothAttributesPresent_returnsTrueAndNoError() {
        // given
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("key")).thenReturn("myKey");
        when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // when
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attrs);
        // then
        assertTrue(result, "Preconditions should be valid when both attributes are supplied");
        verify(action, never()).addError(anyString());
    }

    @Test
    void validPreconditions_whenKeyMissing_returnsFalseAndAddsError() {
        // given
        Attributes attrs = mock(Attributes.class);
        // missing key
        when(attrs.getValue("key")).thenReturn(null);
        when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // when
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attrs);
        // then
        assertFalse(result, "Preconditions should be invalid when the key attribute is missing");
        verify(action).addError(contains("Attribute named [key] cannot be empty"));
        verify(action, never()).addError(contains("datePattern"));
    }

    @Test
    void validPreconditions_whenDatePatternMissing_returnsFalseAndAddsError() {
        // given
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("key")).thenReturn("myKey");
        // missing pattern
        when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        // when
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attrs);
        // then
        assertFalse(result, "Preconditions should be invalid when the datePattern attribute is missing");
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
        verify(action, never()).addError(contains("key"));
    }

    @Test
    void validPreconditions_whenBothAttributesMissing_returnsFalseAndAddsBothErrors() {
        // given
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("key")).thenReturn(null);
        when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        // when
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attrs);
        // then
        assertFalse(result, "Preconditions should be invalid when both attributes are missing");
        verify(action).addError(contains("Attribute named [key] cannot be empty"));
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validPreconditionsProvider")
    void validPreconditions_variousScenarios(PreconditionTestCase tc) {
        // -------------------------------------------------------------
        // Arrange – create (or not) the Attributes mock according to the case.
        // -------------------------------------------------------------
        Attributes attrs = null;
        if (!tc.attributesNull) {
            attrs = mock(Attributes.class);
            // The Action class defines the constant KEY_ATTRIBUTE = "key".
            when(attrs.getValue("key")).thenReturn(tc.key);
            when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(tc.datePattern);
        }
        // -------------------------------------------------------------
        // Act – invoke the method under test.
        // -------------------------------------------------------------
        boolean result = action.validPreconditions(interpretationContext, null, attrs);
        // -------------------------------------------------------------
        // Assert – verify return value and error handling.
        // -------------------------------------------------------------
        assertEquals(tc.expectedResult, result, "Return value does not match expectation for case: " + tc.description);
        if (tc.expectedErrorSubstrings.isEmpty()) {
            // No error should have been added.
            verify(action, never()).addError(anyString());
        } else {
            // Each expected substring must appear in an error message.
            for (String sub : tc.expectedErrorSubstrings) {
                verify(action).addError(contains(sub));
            }
            // Ensure we did not add extra error messages.
            verify(action, times(tc.expectedErrorSubstrings.size())).addError(anyString());
        }
    }

    @Test
    void validPreconditions_nullAttributes_throwsNullPointerException() {
        // given – a null Attributes reference
        Attributes attrs = null;
        // when / then – the method should throw NPE
        assertThrows(NullPointerException.class, () -> action.validPreconditions(interpretationContext, "timestamp", attrs), "Calling validPreconditions with a null Attributes should throw NullPointerException");
    }
}
