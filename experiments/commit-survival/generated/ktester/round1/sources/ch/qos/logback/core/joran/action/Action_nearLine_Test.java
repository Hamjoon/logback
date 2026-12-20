package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class Action_nearLine_Test {

    // -------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Locator mockLocator;

    @Mock
    Attributes // not used directly but required for the abstract methods
    mockAttributes;

    private ConcreteAction actionUnderTest;

    private SaxEventInterpretationContext interpretationContext;

    private static class ConcreteAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // No‑op for the purpose of the test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            // No‑op for the purpose of the test
        }

        @Override
        protected String atLine(SaxEventInterpretationContext intercon) {
            // Not needed for this test
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Action instance for every test
        actionUnderTest = new ConcreteAction();
        // Build a real SaxEventInterpretationContext using the mocked
        // Context and SaxEventInterpreter.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> standardLineNumbers() {
        return Stream.of(// description, line, expected string
        Arguments.of("Standard case", 42, "Near line 42"), Arguments.of("Zero line number", 0, "Near line 0"), Arguments.of("Negative line number", -5, "Near line -5"), Arguments.of("Integer.MAX_VALUE", Integer.MAX_VALUE, "Near line " + Integer.MAX_VALUE), Arguments.of("Integer.MIN_VALUE", Integer.MIN_VALUE, "Near line " + Integer.MIN_VALUE), Arguments.of("Small positive line with large column (column ignored)", 1, "Near line 1"), Arguments.of("Typical positive line", 100, "Near line 100"));
    }

    /**
     * Helper that uses reflection to set the (package‑private) {@code locator}
     * field inside {@link SaxEventInterpretationContext}. The field name is
     * {@code locator} in the Logback source.
     */
    private static void setLocatorViaReflection(SaxEventInterpretationContext ctx, Locator locator) {
        try {
            Class<?> c = ctx.getClass();
            Field field = null;
            // Walk up the hierarchy until we find the field or run out of classes
            while (c != null) {
                try {
                    field = c.getDeclaredField("locator");
                    break;
                } catch (NoSuchFieldException ignored) {
                    c = c.getSuperclass();
                }
            }
            if (field != null) {
                field.setAccessible(true);
                field.set(ctx, locator);
                return;
            }
            // If the field is not present, try a setter method (some Logback versions expose it)
            Method setter = ctx.getClass().getDeclaredMethod("setLocator", Locator.class);
            setter.setAccessible(true);
            setter.invoke(ctx, locator);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set locator via reflection", e);
        }
    }

    // -------------------------------------------------------------
    @Test
    void nearLine_returnsStringContainingCorrectLineNumber() {
        // GIVEN – a Locator that reports line number 123
        when(mockLocator.getLineNumber()).thenReturn(123);
        // Set the locator inside the interpretation context via reflection
        setLocatorViaReflection(interpretationContext, mockLocator);
        // WHEN – the protected method is invoked
        String result = actionUnderTest.nearLine(interpretationContext);
        // THEN – the result must contain the expected line number
        assertEquals("Near line 123", result);
    }

    @Test
    void nearLine_returnsZeroWhenLocatorIsAbsent() {
        // GIVEN – no locator is set (the default is null)
        setLocatorViaReflection(interpretationContext, null);
        // WHEN
        String result = actionUnderTest.nearLine(interpretationContext);
        // THEN – Action.getLineNumber falls back to 0, so the string should reflect that
        assertEquals("Near line 0", result);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("standardLineNumbers")
    void nearLine_returnsCorrectStringForVariousLineNumbers(String description, int lineNumber, String expected) {
        // GIVEN – a Locator that returns the supplied line number
        when(mockLocator.getLineNumber()).thenReturn(lineNumber);
        // The column value is irrelevant for nearLine, but we set it for completeness
        when(mockLocator.getColumnNumber()).thenReturn(0);
        setLocatorViaReflection(interpretationContext, mockLocator);
        // WHEN – the protected method is invoked
        String result = actionUnderTest.nearLine(interpretationContext);
        // THEN – the result must match the expected string
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void nearLine_returnsSentinelWhenLocatorIsNull() {
        // GIVEN – a context with a null locator (the default after construction)
        setLocatorViaReflection(interpretationContext, null);
        // WHEN
        String result = actionUnderTest.nearLine(interpretationContext);
        // THEN – Action.getLineNumber is documented to return -1 in this case
        assertEquals("Near line -1", result);
    }

    @Test
    void nearLine_throwsNullPointerExceptionWhenInterpretationContextIsNull() {
        // GIVEN – a null interpretation context
        SaxEventInterpretationContext nullContext = null;
        // WHEN / THEN – a NPE is expected because the method dereferences the argument
        assertThrows(NullPointerException.class, () -> actionUnderTest.nearLine(nullContext));
    }

    @Test
    void nearLine_propagatesExceptionFromLocatorGetLineNumber() {
        // GIVEN – a locator that throws when getLineNumber() is called
        Locator badLocator = mock(Locator.class);
        when(badLocator.getLineNumber()).thenThrow(new RuntimeException("line number failure"));
        // Attach the bad locator to a real context
        setLocatorViaReflection(interpretationContext, badLocator);
        // WHEN / THEN – the RuntimeException should propagate
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> actionUnderTest.nearLine(interpretationContext));
        assertEquals("line number failure", thrown.getMessage());
    }

    @Test
    void nearLine_propagatesExceptionFromStaticGetLineNumber() {
        // GIVEN – mock the static Action.getLineNumber to throw an UnsupportedOperationException
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(any())).thenThrow(new UnsupportedOperationException("unsupported"));
            // The concrete action still receives a (valid) context; the static call will fail
            SaxEventInterpretationContext anyContext = mock(SaxEventInterpretationContext.class);
            // WHEN / THEN – the UnsupportedOperationException should bubble up
            UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> actionUnderTest.nearLine(anyContext));
            assertEquals("unsupported", thrown.getMessage());
        }
    }

    @Test
    void nearLine_returnsMinusOneWhenLocatorIsAbsent() {
        // GIVEN – no locator is set (the default is null)
        setLocatorViaReflection(interpretationContext, null);
        // WHEN
        String result = actionUnderTest.nearLine(interpretationContext);
        // THEN – Action.getLineNumber falls back to -1, so the string should reflect that
        assertEquals("Near line -1", result);
    }
}
