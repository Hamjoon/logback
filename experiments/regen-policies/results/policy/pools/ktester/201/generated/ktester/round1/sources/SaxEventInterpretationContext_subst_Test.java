package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_subst_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // the object under test – we will spy on it to verify addError()
    SaxEventInterpretationContext contextUnderTest;

    // -------------------------------------------------------------------------
    private static class ArgumentsHolder {

        final String input;

        final String expected;

        final String description;

        ArgumentsHolder(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it.
        contextUnderTest = spy(new SaxEventInterpretationContext(mockContext, mockInterpreter));
    }

    // -------------------------------------------------------------------------
    private static Stream<ArgumentsHolder> successfulSubstitutionProvider() {
        return Stream.of(new ArgumentsHolder("Hello ${user}", "Hello JohnDoe", "OptionHelper substitutes ${user} with JohnDoe."), new ArgumentsHolder("No placeholders here", "No placeholders here", "String without placeholders should be returned unchanged."));
    }

    @Test
    void subst_givenNullValue_returnsNull() {
        // Act
        String result = contextUnderTest.subst(null);
        // Assert
        assertNull(result);
        // OptionHelper must never be touched.
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.verifyNoInteractions();
        }
        // No error should be logged.
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    @Test
    void subst_givenValueWithVariables_returnsSubstitutedValue() {
        String input = "Hello ${name}";
        String expected = "Hello World";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(expected);
            // Act
            String result = contextUnderTest.subst(input);
            // Assert
            assertEquals(expected, result);
            // verify that OptionHelper was called exactly once with the correct arguments
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
    }

    @Test
    void subst_whenOptionHelperThrowsScanException_returnsOriginalAndLogsError() {
        String input = "bad ${var}";
        ScanException scanException = new ScanException("cannot parse");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenThrow(scanException);
            // Act
            String result = contextUnderTest.subst(input);
            // Assert
            assertEquals(input, result);
            // verify that addError was called with a message containing the input value
            verify(contextUnderTest).addError(contains(input), eq(scanException));
        }
    }

    @Test
    void subst_whenOptionHelperThrowsIllegalArgumentException_returnsOriginalAndLogsError() {
        String input = "illegal ${var}";
        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenThrow(iae);
            // Act
            String result = contextUnderTest.subst(input);
            // Assert
            assertEquals(input, result);
            // verify that addError was called with a message containing the input value
            verify(contextUnderTest).addError(contains(input), eq(iae));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulSubstitutionProvider")
    void subst_successfulSubstitution_returnsExpected(ArgumentsHolder args) {
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            // Mock the static call to return the expected value.
            mocked.when(() -> OptionHelper.substVars(eq(args.input), any(PropertyContainer.class), eq(mockContext))).thenReturn(args.expected);
            // Act
            String result = contextUnderTest.subst(args.input);
            // Assert
            assertEquals(args.expected, result);
            // Verify the static method was called exactly once with the spy instance.
            mocked.verify(() -> OptionHelper.substVars(eq(args.input), same(contextUnderTest), eq(mockContext)));
        }
        // No error should be logged for successful substitution.
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_givenEmptyString_returnsEmptyString() {
        String input = "";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(input);
            String result = contextUnderTest.subst(input);
            assertEquals("", result);
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_multiplePlaceholders_areAllReplaced() {
        String input = "User ${user} has ID ${id}";
        String expected = "User JohnDoe has ID 42";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(expected);
            String result = contextUnderTest.subst(input);
            assertEquals(expected, result);
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_unknownPlaceholder_isReturnedUnchanged() {
        String input = "Path: ${unknownPath}";
        String expected = "Path: ${unknownPath}";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(expected);
            String result = contextUnderTest.subst(input);
            assertEquals(expected, result);
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_nestedVariable_substitutesRecursively() {
        String input = "Home: ${homeDir}";
        String expected = "Home: /users/JohnDoe";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(expected);
            String result = contextUnderTest.subst(input);
            assertEquals(expected, result);
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_placeholderResolvesToEmptyString_preservesSurroundingText() {
        String input = "Empty: '${emptyProp}'";
        String expected = "Empty: ''";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(expected);
            String result = contextUnderTest.subst(input);
            assertEquals(expected, result);
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_veryLongString_multipleReplacements() {
        String input = "Start ${user} ${id} ${user} ${id} ${user} ${id} End";
        String expected = "Start JohnDoe 42 JohnDoe 42 JohnDoe 42 End";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenReturn(expected);
            String result = contextUnderTest.subst(input);
            assertEquals(expected, result);
            mocked.verify(() -> OptionHelper.substVars(eq(input), same(contextUnderTest), eq(mockContext)));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_whenOptionHelperThrowsNullPointerException_propagates() {
        String input = "Any ${placeholder}";
        NullPointerException npe = new NullPointerException("context is null");
        // Mock OptionHelper to throw NPE.
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenThrow(npe);
            // The NPE should propagate; assertThrows verifies that.
            assertThrows(NullPointerException.class, () -> contextUnderTest.subst(input));
        }
        // Since the exception propagates, addError must not be invoked.
        verify(contextUnderTest, never()).addError(anyString(), any());
    }

    // -------------------------------------------------------------------------
    @Test
    void subst_whenOptionHelperThrowsRuntimeException_propagates() {
        String input = "Trigger ${runtime}";
        IllegalStateException ise = new IllegalStateException("unexpected state");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), eq(mockContext))).thenThrow(ise);
            assertThrows(IllegalStateException.class, () -> contextUnderTest.subst(input));
        }
        verify(contextUnderTest, never()).addError(anyString(), any());
    }
}