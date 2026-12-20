package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.pattern.parser.Parser;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_start_Test {

    private TestHTMLLayoutBase layout;

    private Context mockContext;

    /**
     * Minimal concrete implementation of the abstract HTMLLayoutBase
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation – the actual content is irrelevant for the tests
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a *spy* so that protected methods (e.g. addError) can be verified
        layout = spy(new TestHTMLLayoutBase());
        mockContext = mock(Context.class);
        layout.setContext(mockContext);
    }

    @Test
    void testStartWithValidPattern() {
        // GIVEN
        layout.setPattern("%msg");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<Object> mockHead = mock(Converter.class);
        // Mock the construction of Parser<E>
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            doNothing().when(parserMock).setContext(any());
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHead);
        });
            // Mock static call to ConverterUtil.startConverters(...)
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // WHEN
            layout.start();
            // THEN
            assertTrue(layout.isStarted(), "Layout should be marked as started when pattern is valid");
            // verify that startConverters was invoked with the compiled head
            mockedUtil.verify(() -> ConverterUtil.startConverters(mockHead), times(1));
        }
    }

    @Test
    void testStartWithInvalidPattern() {
        // GIVEN
        layout.setPattern("INVALID_PATTERN");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            doNothing().when(parserMock).setContext(any());
            when(parserMock.parse()).thenThrow(new ScanException("bad pattern"));
        })) {
            // WHEN
            layout.start();
            // THEN
            assertFalse(layout.isStarted(), "Layout must not be started when pattern parsing fails");
            // verify that addError was invoked (protected method, accessible because layout is a spy)
            verify(layout).addError(eq("Incorrect pattern found"), any(ScanException.class));
        }
    }

    /* --------------------------------------------------------------
     *  3. COMPILE THROWS ScanException
     * -------------------------------------------------------------- */
    @Test
    void testStartWhenCompileThrowsScanException() {
        // GIVEN
        layout.setPattern("%msg%n");
        Node mockNode = mock(Node.class);
        ScanException compileException = new ScanException("compile failure");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            doNothing().when(parserMock).setContext(any());
            when(parserMock.parse()).thenReturn(mockNode);
            // Mockito cannot throw a checked exception from a method that does not declare it.
            // Therefore we wrap the ScanException in a RuntimeException; the production code
            // will unwrap it and treat the cause as the real problem.
            when(parserMock.compile(eq(mockNode), anyMap())).thenThrow(new RuntimeException(compileException));
        })) {
            // WHEN
            layout.start();
            // THEN
            assertFalse(layout.isStarted(), "Layout must not be started when compile throws ScanException");
            // The implementation unwraps the RuntimeException and forwards the original ScanException.
            verify(layout).addError(eq("Incorrect pattern found"), eq(compileException));
        }
    }

    /* --------------------------------------------------------------
     *  4. startConverters throws RuntimeException (propagates)
     * -------------------------------------------------------------- */
    @Test
    void testStartWhenStartConvertersThrowsRuntimeException() {
        // GIVEN
        layout.setPattern("%msg%n");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<Object> mockHead = mock(Converter.class);
        RuntimeException runtimeEx = new IllegalStateException("converter start failed");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            doNothing().when(parserMock).setContext(any());
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHead);
        });
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            mockedUtil.when(() -> ConverterUtil.startConverters(mockHead)).thenThrow(runtimeEx);
            // WHEN / THEN
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> layout.start(), "RuntimeException from startConverters should propagate");
            assertSame(runtimeEx, thrown, "The thrown exception must be the same as the one from startConverters");
            assertFalse(layout.isStarted(), "Layout must not be marked as started when startConverters fails");
        }
    }

    /* --------------------------------------------------------------
     *  5. NULL PATTERN – NullPointerException propagates
     * -------------------------------------------------------------- */
    @Test
    void testStartWithNullPatternThrowsNPE() {
        // GIVEN
        layout.setPattern(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> layout.start(), "A null pattern should cause a NullPointerException");
        assertFalse(layout.isStarted(), "Layout must not be started when a NPE occurs");
    }

    /* --------------------------------------------------------------
     *  6. NULL CONTEXT – NullPointerException propagates
     * -------------------------------------------------------------- */
    @Test
    void testStartWithNullContextThrowsNPE() {
        // GIVEN
        layout.setPattern("%msg%n");
        // deliberately null
        layout.setContext(null);
        // Mock Parser to throw NPE when setContext(null) is called
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            doThrow(new NullPointerException("context is null")).when(parserMock).setContext(isNull());
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> layout.start(), "Calling setContext(null) should result a NullPointerException");
            assertFalse(layout.isStarted(), "Layout must not be started when a NPE occurs");
        }
    }

    /* --------------------------------------------------------------
     *  7. EFFECTIVE CONVERTER MAP IS NULL – NullPointerException propagates
     * -------------------------------------------------------------- */
    @Test
    void testStartWithEffectiveMapNullThrowsNPE() {
        // GIVEN
        layout.setPattern("%msg%n");
        // Stub getEffectiveConverterMap() to return null (layout is already a spy)
        doReturn(null).when(layout).getEffectiveConverterMap();
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<Object> mockHead = mock(Converter.class);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            doNothing().when(parserMock).setContext(any());
            when(parserMock.parse()).thenReturn(mockNode);
            // compile will be called with a null map, leading to NPE inside parser
            when(parserMock.compile(eq(mockNode), isNull())).thenThrow(new NullPointerException("effective map is null"));
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> layout.start(), "A null effective converter map should cause a NullPointerException");
            assertFalse(layout.isStarted(), "Layout must not be started when a NPE occurs");
        }
    }
}
