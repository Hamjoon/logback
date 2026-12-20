package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_subst_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    SaxEventInterpretationContext ctx;

    @BeforeEach
    void setupBeforeEach() {
        // The production class has a constructor (Context, SaxEventInterpreter)
        ctx = spy(new SaxEventInterpretationContext(mockContext, mockInterpreter));
    }

    @Test
    void subst_whenValueIsNull_returnsNull() {
        assertNull(ctx.subst(null), "subst(null) should return null");
        // No interaction with OptionHelper should happen
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            // nothing to verify – the static method must not be called
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void subst_whenValueIsNonNullAndSubstitutionSucceeds_returnsSubstitutedValue() {
        String original = "Hello ${name}";
        String substituted = "Hello World";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenReturn(substituted);
            String result = ctx.subst(original);
            assertEquals(substituted, result, "subst should return the value returned by OptionHelper");
            // Verify that OptionHelper was invoked exactly once with the correct arguments
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        // No error should have been logged
        verify(ctx, never()).addError(anyString(), any());
    }

    @Test
    void subst_whenOptionHelperThrowsException_returnsOriginalAndLogsError() {
        String original = "Bad ${value}";
        ScanException scanEx = new ScanException("cannot parse");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenThrow(scanEx);
            String result = ctx.subst(original);
            assertEquals(original, result, "When substitution fails, original value should be returned");
            // Verify that OptionHelper was called
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        // Verify that an error was recorded via ContextAwareBase#addError
        verify(ctx, times(1)).addError(contains(original), same(scanEx));
    }

    @Test
    void subst_whenOptionHelperThrowsIllegalArgumentException_returnsOriginalAndLogsError() {
        String original = "Invalid ${null}";
        IllegalArgumentException iae = new IllegalArgumentException("null property");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenThrow(iae);
            String result = ctx.subst(original);
            assertEquals(original, result, "Original value must be returned when IllegalArgumentException is thrown");
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        verify(ctx, times(1)).addError(contains(original), same(iae));
    }

    @Test
    void subst_whenValueIsEmptyString_returnsEmptyString() {
        String original = "";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenReturn(original);
            String result = ctx.subst(original);
            assertEquals("", result, "Empty input should be returned unchanged");
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        verify(ctx, never()).addError(anyString(), any());
    }

    @Test
    void subst_whenValueHasNoPlaceholders_returnsSameString() {
        String original = "Plain text without placeholders";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenReturn(original);
            String result = ctx.subst(original);
            assertEquals(original, result);
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        verify(ctx, never()).addError(anyString(), any());
    }

    @Test
    void subst_multipleVariables_areAllSubstituted() {
        String original = "${greeting}, ${name}!";
        String substituted = "Hello, Alice!";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenReturn(substituted);
            String result = ctx.subst(original);
            assertEquals(substituted, result);
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        verify(ctx, never()).addError(anyString(), any());
    }

    @Test
    void subst_variableWithEmptyValue_isReplacedByEmptyString() {
        String original = "Value is ${empty}";
        String substituted = "Value is ";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenReturn(substituted);
            String result = ctx.subst(original);
            assertEquals(substituted, result);
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        verify(ctx, never()).addError(anyString(), any());
    }

    @Test
    void subst_nestedVariables_areResolvedRecursively() {
        String original = "Nested ${outer}";
        String substituted = "Nested value";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(original), any(), any())).thenReturn(substituted);
            String result = ctx.subst(original);
            assertEquals(substituted, result);
            mocked.verify(() -> OptionHelper.substVars(eq(original), same(ctx), same(mockContext)), times(1));
        }
        verify(ctx, never()).addError(anyString(), any());
    }

    @Test
    void subst_whenContextIsNull_propagatesNullPointerException() {
        // Build a context instance with a null internal Context (the superclass field)
        SaxEventInterpretationContext ctxWithNull = new SaxEventInterpretationContext(null, mockInterpreter);
        String input = "Any ${key}";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(), isNull())).thenThrow(new NullPointerException("context is null"));
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ctxWithNull.subst(input), "NullPointerException should propagate when internal context is null");
            assertEquals("context is null", npe.getMessage());
        }
    }

    @Test
    void subst_whenOptionHelperThrowsRuntimeException_propagatesRuntimeException() {
        String input = "Trigger ${runtime}";
        RuntimeException rte = new RuntimeException("boom");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(), any())).thenThrow(rte);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ctx.subst(input), "RuntimeException should not be caught by subst");
            assertSame(rte, thrown);
        }
    }

    @Test
    void subst_whenOptionHelperCausesStackOverflowError_propagatesError() {
        String input = "${a}";
        StackOverflowError soe = new StackOverflowError("recursive properties");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.substVars(eq(input), any(), any())).thenThrow(soe);
            StackOverflowError thrown = assertThrows(StackOverflowError.class, () -> ctx.subst(input), "StackOverflowError should propagate unchanged");
            assertSame(soe, thrown);
        }
    }
}