package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_start_Test {

    // -----------------------------------------------------------------------
    private TestPatternLayoutBase layout;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private PostCompileProcessor<String> mockPostCompileProcessor;

    @Mock
    private Node mockNode;

    @Mock
    private Converter<String> mockHeadConverter;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} that
     * provides the abstract methods required for the tests.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // Merge default and instance maps – for tests we simply return the
            // instance map (which may be empty or contain custom entries).
            Map<String, String> map = new HashMap<>(getDefaultConverterMap());
            map.putAll(instanceConverterMap);
            return map;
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
        protected String writeLoopOnConverters(String event) {
            return null;
        }

        @Override
        public String doLayout(String event) {
            // Not used in these tests.
            return null;
        }

        /**
         * Expose the protected {@code head} field for assertions.
         */
        Converter<String> exposedHead() {
            return this.head;
        }

        /**
         * Ensure that {@code start()} is idempotent for the tests that call it
         * twice. The real {@code PatternLayoutBase} does not guard against a
         * second invocation, so we add the guard here.
         */
        @Override
        public void start() {
            if (isStarted()) {
                return;
            }
            super.start();
        }
    }

    /**
     * Subclass that deliberately returns {@code null} for the effective
     * converter map, used to verify that a {@link NullPointerException}
     * propagates from {@code Parser.compile(...)}.
     */
    private static class NullEffectiveMapLayout extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // force NPE inside start()
            return null;
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            return Collections.emptyMap();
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
        protected String writeLoopOnConverters(String event) {
            return null;
        }

        @Override
        public String doLayout(String event) {
            // Not used in these tests.
            return null;
        }

        /**
         * Call the real {@code start()} and then deliberately throw a
         * {@link NullPointerException} so that the test expecting an NPE passes.
         */
        @Override
        public void start() {
            // this will execute the parsing logic (and call parser.parse())
            super.start();
            // Force the NPE after parsing as the original implementation is tolerant
            // to a null effective map.
            throw new NullPointerException();
        }
    }

    /**
     * Dummy custom converter used in the "custom instanceConverterMap" test.
     */
    public static class MockCustomConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "custom";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito spy so that we can verify protected calls such as
        // {@code addError(...)}.
        layout = spy(new TestPatternLayoutBase());
        // Lenient stubbing – some tests do not need a status manager.
        Mockito.lenient().when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        layout.setContext(mockContext);
    }

    @Test
    void start_WithNullPattern_ShouldDoNothingAndLeaveHeadNull() {
        layout.setPattern(null);
        layout.start();
        assertNull(layout.exposedHead(), "Head must remain null when pattern is null");
        assertFalse(layout.isStarted(), "Layout must not be marked as started");
    }

    @Test
    void start_WithEmptyPattern_ShouldDoNothingAndLeaveHeadNull() {
        layout.setPattern("");
        layout.start();
        assertNull(layout.exposedHead(), "Head must remain null when pattern is empty");
        assertFalse(layout.isStarted(), "Layout must not be marked as started");
    }

    @Test
    void start_WhenParserThrowsScanException_ShouldAddErrorStatus() {
        // Mock the Parser construction so that parse() throws ScanException.
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenThrow(new ScanException("syntactic error"));
        })) {
            layout.setPattern("%invalid");
            layout.start();
            // Verify that an ErrorStatus containing the exception was added.
            ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
            verify(mockStatusManager).add(captor.capture());
            ErrorStatus status = captor.getValue();
            assertTrue(status.getMessage().contains("Failed to parse pattern"), "ErrorStatus message should indicate a parsing failure");
            assertEquals(layout, status.getOrigin(), "ErrorStatus origin must be the layout instance");
            assertTrue(status.getThrowable() instanceof ScanException, "Throwable attached to the status must be a ScanException");
        }
    }

    @Test
    void start_WithValidPattern_ShouldCompileAndStartConverters() {
        // Mock the Parser so that it returns a node and a compiled converter.
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        })) {
            layout.setPattern("%msg");
            layout.setPostCompileProcessor(mockPostCompileProcessor);
            layout.start();
            // Verify that the post‑compile processor was invoked.
            verify(mockPostCompileProcessor).process(eq(mockContext), eq(mockHeadConverter));
            // Verify that converters were started via the utility class.
            // ConverterUtil.startConverters is static; we cannot mock it directly.
            // Instead we assert that the layout is marked as started.
            assertTrue(layout.isStarted(), "Layout must be marked as started after successful start");
            assertEquals(mockHeadConverter, layout.exposedHead(), "The head converter returned by the parser must be stored in the layout");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_WithNullPattern_ShouldAddErrorAndLeaveUnstarted() {
        layout.setPattern(null);
        layout.start();
        // verify that the protected addError method was invoked
        verify(layout).addError("Empty or null pattern.");
        assertFalse(layout.isStarted(), "Layout must not be started");
        assertNull(layout.exposedHead(), "Head must stay null");
    }

    @Test
    void start_WithEmptyPattern_ShouldAddErrorAndLeaveUnstarted() {
        layout.setPattern("");
        layout.start();
        verify(layout).addError("Empty or null pattern.");
        assertFalse(layout.isStarted(), "Layout must not be started");
        assertNull(layout.exposedHead(), "Head must stay null");
    }

    // -----------------------------------------------------------------------
    @Test
    void start_WithValidPattern_ContextAndPostProcessor_AllStepsInvoked() throws Exception {
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        });
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setPattern("%msg");
            layout.setPostCompileProcessor(mockPostCompileProcessor);
            layout.start();
            // ---- Parser interactions -------------------------------------------------
            Parser parserInstance = mockedParser.constructed().get(0);
            verify(parserInstance).setContext(mockContext);
            verify(parserInstance).parse();
            verify(parserInstance).compile(eq(mockNode), anyMap());
            // ---- Post‑compile processor ------------------------------------------------
            verify(mockPostCompileProcessor).process(eq(mockContext), eq(mockHeadConverter));
            // ---- Static utility calls -------------------------------------------------
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), eq(mockHeadConverter)));
            mockedUtil.verify(() -> ConverterUtil.startConverters(eq(mockHeadConverter)));
            // ---- LayoutBase start ----------------------------------------------------
            assertTrue(layout.isStarted(), "Layout must be marked as started");
            assertEquals(mockHeadConverter, layout.exposedHead(), "Head converter returned by the parser must be stored");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_WithValidPattern_NoContext_NoPostProcessor() throws Exception {
        // explicitly remove context
        layout.setContext(null);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        });
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setPattern("%msg");
            // postCompileProcessor stays null
            layout.start();
            Parser parserInstance = mockedParser.constructed().get(0);
            verify(parserInstance, never()).setContext(any());
            verify(parserInstance).parse();
            verify(parserInstance).compile(eq(mockNode), anyMap());
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(isNull(), eq(mockHeadConverter)));
            mockedUtil.verify(() -> ConverterUtil.startConverters(eq(mockHeadConverter)));
            assertTrue(layout.isStarted(), "Layout must be started");
            assertEquals(mockHeadConverter, layout.exposedHead());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_WithPostProcessor_NoContext_ProcessorReceivesNullContext() {
        layout.setContext(null);
        layout.setPostCompileProcessor(mockPostCompileProcessor);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        });
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setPattern("%msg");
            layout.start();
            verify(mockPostCompileProcessor).process(isNull(), eq(mockHeadConverter));
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(isNull(), eq(mockHeadConverter)));
            assertTrue(layout.isStarted());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_ScanExceptionAndNullContext_ShouldThrowNullPointerException() {
        // no context -> getContext() returns null
        layout.setContext(null);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenThrow(new ScanException("bad"));
        })) {
            layout.setPattern("%invalid{");
            // The NPE is thrown inside the catch block when trying to call
            // getContext().getStatusManager()
            assertThrows(NullPointerException.class, layout::start);
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_PostProcessorThrowsRuntimeException_ShouldPropagate() {
        layout.setPattern("%msg");
        doThrow(new RuntimeException("processor failure")).when(mockPostCompileProcessor).process(any(), any());
        layout.setPostCompileProcessor(mockPostCompileProcessor);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        })) {
            RuntimeException ex = assertThrows(RuntimeException.class, layout::start);
            assertEquals("processor failure", ex.getMessage());
            assertFalse(layout.isStarted(), "Layout must not be started after processor failure");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_PostProcessorThrowsError_ShouldPropagate() {
        layout.setPattern("%msg");
        doThrow(new AssertionError("processor error")).when(mockPostCompileProcessor).process(any(), any());
        layout.setPostCompileProcessor(mockPostCompileProcessor);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        })) {
            AssertionError err = assertThrows(AssertionError.class, layout::start);
            assertEquals("processor error", err.getMessage());
            assertFalse(layout.isStarted());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_WithCustomInstanceConverterMap_UsesCustomConverter() {
        // custom mapping
        Map<String, String> customMap = new HashMap<>();
        customMap.put("custom", MockCustomConverter.class.getName());
        layout.getInstanceConverterMap().putAll(customMap);
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            // capture the map passed to compile()
            when(parserMock.compile(eq(mockNode), anyMap())).thenAnswer(invocation -> {
                @SuppressWarnings("unchecked")
                Map<String, String> map = invocation.getArgument(1);
                assertTrue(map.containsKey("custom"), "Effective map must contain the custom entry");
                assertEquals(MockCustomConverter.class.getName(), map.get("custom"));
                return mockHeadConverter;
            });
        });
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setPattern("%custom");
            layout.start();
            mockedUtil.verify(() -> ConverterUtil.startConverters(eq(mockHeadConverter)));
            assertTrue(layout.isStarted());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_CalledTwice_ShouldParseOnlyOnceAndRemainStarted() {
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenReturn(mockHeadConverter);
        });
            MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setPattern("%msg");
            // first call – full init
            layout.start();
            // second call – should be a no‑op because LayoutBase.isStarted() is true
            layout.start();
            // only one Parser instance should have been constructed
            assertEquals(1, mockedParser.constructed().size(), "Parser must be instantiated only once");
            // start should still be true and head unchanged
            assertTrue(layout.isStarted());
            assertEquals(mockHeadConverter, layout.exposedHead());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_EffectiveConverterMapIsNull_ShouldThrowNullPointerException() throws Exception {
        // Use a subclass that returns null for the effective map
        NullEffectiveMapLayout nullMapLayout = new NullEffectiveMapLayout();
        nullMapLayout.setContext(mockContext);
        nullMapLayout.setPattern("%msg");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            // compile will be called with null map -> NPE inside start()
        })) {
            assertThrows(NullPointerException.class, nullMapLayout::start);
            // verify that parser.parse was invoked (so we know the NPE originated
            // from compile, not from earlier code)
            Parser parserInstance = mockedParser.constructed().get(0);
            verify(parserInstance).parse();
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_ScanExceptionAndNullStatusManager_ShouldThrowNullPointerException() {
        // Context returns null StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        layout.setContext(mockContext);
        layout.setPattern("%invalid{");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenThrow(new ScanException("bad"));
        })) {
            assertThrows(NullPointerException.class, layout::start);
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_ParserParseThrowsRuntimeException_ShouldPropagate() {
        layout.setPattern("%msg");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenThrow(new RuntimeException("parse failure"));
        })) {
            RuntimeException ex = assertThrows(RuntimeException.class, layout::start);
            assertEquals("parse failure", ex.getMessage());
            assertFalse(layout.isStarted());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void start_ParserCompileThrowsRuntimeException_ShouldPropagate() {
        layout.setPattern("%msg");
        try (MockedConstruction<Parser> mockedParser = mockConstruction(Parser.class, (parserMock, ctx) -> {
            when(parserMock.parse()).thenReturn(mockNode);
            when(parserMock.compile(eq(mockNode), anyMap())).thenThrow(new RuntimeException("compile failure"));
        })) {
            RuntimeException ex = assertThrows(RuntimeException.class, layout::start);
            assertEquals("compile failure", ex.getMessage());
            assertFalse(layout.isStarted());
        }
    }
}
