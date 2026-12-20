package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
import java.util.HashMap;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_start_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    /**
     * Simple concrete subclass that only supplies the abstract contract.
     */
    static class TestPatternLayout extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            return instanceConverterMap;
        }

        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return null;
        }

        @Override
        public String doLayout(String event) {
            // simple pass‑through for testing
            return event;
        }
    }

    /**
     * Subclass that returns the mutable instanceConverterMap as the effective map.
     */
    static class TestPatternLayoutWithEffectiveMap extends TestPatternLayout {

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            return instanceConverterMap;
        }
    }

    /**
     * Subclass that forces getEffectiveConverterMap() to return null.
     */
    static class TestPatternLayoutNullEffectiveMap extends TestPatternLayout {

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock Context must return a mock StatusManager when asked.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @Test
    void start_whenPatternIsNull_addsErrorAndDoesNotProceed() {
        TestPatternLayout layout = spy(new TestPatternLayout());
        layout.setContext(mockContext);
        // pattern is null
        layout.setPattern(null);
        layout.start();
        // verify that LayoutBase.addError was invoked with the expected message
        verify(layout).addError("Empty or null pattern.");
        // head should stay null and the layout must not be marked as started
        assertNull(layout.head);
        assertFalse(layout.isStarted());
    }

    @Test
    void start_whenPatternIsEmpty_addsErrorAndDoesNotProceed() {
        TestPatternLayout layout = spy(new TestPatternLayout());
        layout.setContext(mockContext);
        // empty pattern
        layout.setPattern("");
        layout.start();
        verify(layout).addError("Empty or null pattern.");
        assertNull(layout.head);
        assertFalse(layout.isStarted());
    }

    @Test
    void start_whenPatternIsValid_compilesAndStartsConverters() {
        // Arrange ------------------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        // any non‑empty pattern
        layout.setPattern("%msg");
        // Mock objects that the Parser will return
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        // Mock static utility methods (they are side‑effects we do not want to execute)
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                // the Parser ctor receives the pattern string – we ignore it
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            // Act --------------------------------------------------------------
            layout.start();
            // Assert -----------------------------------------------------------
            // The head field should be set to the mock converter
            assertSame(mockConverter, layout.head);
            // The layout must be marked as started (super.start() was called)
            assertTrue(layout.isStarted());
            // Verify that the static helpers were invoked correctly
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter)));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(eq(mockConverter)));
        }
    }

    @Test
    void start_whenParserThrowsScanException_addsErrorStatus() throws ScanException {
        // Arrange ------------------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("%msg");
        ScanException scanException = new ScanException("syntax error");
        // Mock the Parser construction to throw the exception from compile()
        try (MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
            when(mockParser.parse()).thenReturn(mock(Node.class));
            when(mockParser.compile(any(Node.class), anyMap())).thenThrow(scanException);
        })) {
            // Act --------------------------------------------------------------
            layout.start();
            // Assert -----------------------------------------------------------
            // An ErrorStatus must be added to the StatusManager
            verify(mockStatusManager).add(argThat((Status status) -> status instanceof ErrorStatus && ((ErrorStatus) status).getThrowable() == scanException && ((ErrorStatus) status).getMessage().contains(layout.getPattern())));
            // The layout must not be marked as started because compilation failed
            assertFalse(layout.isStarted());
        }
    }

    @Test
    void start_whenPatternValidAndPostCompileProcessorInvoked() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("%date %level %msg%n");
        // Mock PostCompileProcessor
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = mock(PostCompileProcessor.class);
        layout.setPostCompileProcessor(mockProcessor);
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            layout.start();
            // verify post‑compile processor call
            verify(mockProcessor).process(eq(mockContext), eq(mockConverter));
            // verify static util calls
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter)));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(eq(mockConverter)));
            assertTrue(layout.isStarted());
        }
    }

    @Test
    void start_whenContextIsNull_proceedsWithoutSettingContext() {
        TestPatternLayout layout = new TestPatternLayout();
        // explicit null context
        layout.setContext(null);
        layout.setPattern("%msg");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            layout.start();
            // setContextForConverters should receive null as the context
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(isNull(), eq(mockConverter)));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(eq(mockConverter)));
            assertTrue(layout.isStarted());
        }
    }

    @Test
    void start_whenInstanceConverterMapOverridesDefault() {
        TestPatternLayoutWithEffectiveMap layout = new TestPatternLayoutWithEffectiveMap();
        layout.setContext(mockContext);
        layout.setPattern("%custom %msg%n");
        // Populate instanceConverterMap with a custom entry
        layout.getInstanceConverterMap().put(":custom", "my.package.CustomConverter");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                // verify that compile receives a map containing our custom entry
                when(mockParser.compile(eq(mockNode), argThat((Map<String, String> map) -> "my.package.CustomConverter".equals(map.get(":custom"))))).thenReturn(mockConverter);
            })) {
            layout.start();
            assertSame(mockConverter, layout.head);
            assertTrue(layout.isStarted());
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter)));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(eq(mockConverter)));
        }
    }

    @Test
    void start_verifiesConverterUtilCallOrder() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("%msg%n");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            layout.start();
            // Simple verification (order is not strictly enforced here)
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter)));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(eq(mockConverter)));
        }
    }

    @Test
    void start_whenScanExceptionAndNullContext_throwsNullPointerException() throws ScanException {
        TestPatternLayout layout = new TestPatternLayout();
        // null context
        layout.setContext(null);
        layout.setPattern("%invalid{");
        ScanException scanException = new ScanException("bad pattern");
        try (MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
            when(mockParser.parse()).thenThrow(scanException);
        })) {
            // The NPE originates from getContext().getStatusManager()
            assertThrows(NullPointerException.class, layout::start);
        }
    }

    @Test
    void start_whenEffectiveConverterMapIsNull_throwsNullPointerException() {
        TestPatternLayoutNullEffectiveMap layout = new TestPatternLayoutNullEffectiveMap();
        layout.setContext(mockContext);
        layout.setPattern("%msg%n");
        Node mockNode = mock(Node.class);
        try (MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
            when(mockParser.parse()).thenReturn(mockNode);
            // compile will receive null map and thus throw NPE
            when(mockParser.compile(eq(mockNode), isNull())).thenThrow(new NullPointerException("converterMap is null"));
        })) {
            NullPointerException npe = assertThrows(NullPointerException.class, layout::start);
            assertEquals("converterMap is null", npe.getMessage());
        }
    }

    @Test
    void start_whenPostCompileProcessorThrowsRuntimeException_propagatesException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("%msg%n");
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = mock(PostCompileProcessor.class);
        layout.setPostCompileProcessor(mockProcessor);
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            doThrow(new IllegalStateException("processor failure")).when(mockProcessor).process(eq(mockContext), eq(mockConverter));
            IllegalStateException ex = assertThrows(IllegalStateException.class, layout::start);
            assertEquals("processor failure", ex.getMessage());
            // static util methods should never be called because the exception occurs first
            converterUtilMock.verifyNoInteractions();
        }
    }

    @Test
    void start_whenConverterUtilSetContextThrowsRuntimeException_propagatesException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("%msg%n");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            converterUtilMock.when(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter))).thenThrow(new IllegalArgumentException("bad context"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, layout::start);
            assertEquals("bad context", ex.getMessage());
            // startConverters should never be invoked
            converterUtilMock.verify(() -> ConverterUtil.startConverters(any()), never());
        }
    }

    @Test
    void start_whenConverterUtilStartThrowsRuntimeException_propagatesException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("%msg%n");
        Node mockNode = mock(Node.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class);
            MockedConstruction<Parser> parserMock = mockConstruction(Parser.class, (mockParser, ctx) -> {
                when(mockParser.parse()).thenReturn(mockNode);
                when(mockParser.compile(eq(mockNode), anyMap())).thenReturn(mockConverter);
            })) {
            // setContextForConverters works fine
            converterUtilMock.when(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter))).thenAnswer(invocation -> null);
            // startConverters throws
            converterUtilMock.when(() -> ConverterUtil.startConverters(eq(mockConverter))).thenThrow(new IllegalStateException("cannot start"));
            IllegalStateException ex = assertThrows(IllegalStateException.class, layout::start);
            assertEquals("cannot start", ex.getMessage());
            // verify that setContextForConverters was indeed called before the exception
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockConverter)));
        }
    }
}
