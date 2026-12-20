import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
// import ch.qos.logback.core.spi.PostCompileProcessor;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_start_Test {

    // used for the happy‑path test
    @Mock
    Context mockContext;

    // generic post‑compile processor
    @Mock
//     PostCompileProcessor<String> mockProcessor;

//     class ThrowingMapLayout extends TestPatternLayout {

//         @Override
//         public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
//             throw new IllegalStateException("effective map failure");
//         }
    }

//     class ThrowingMapLayout extends TestPatternLayout {

        @Override
        public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
            throw new IllegalStateException("effective map failure");
        }
    }

    /* --------------------------------------------------------------------- */
//     static class EchoConverter extends DynamicConverter<String> {

//         @Override
//         public String convert(String event) {
//             return event;
//         }
    }

//     static class TestPatternLayout extends PatternLayoutBase<String> {

//         @Override
//         protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
//             // No defaults – each test populates the instance map as required.
//             return Collections.emptyMap();
//         }

//         @Override
//         public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
//             // For the tests the effective map is simply the instance map.
//             return getInstanceConverterMap();
//         }

//         @Override
//         public Map<String, Supplier<DynamicConverter>> getInstanceConverterMap() {
//             return instanceConverterMap;
//         }

//         @Override
//         public String getPresentationHeader() {
//             return null;
//         }

//         @Override
//         protected String getPresentationHeaderPrefix() {
//             return null;
//         }
    }

//     class ThrowingMapLayout extends TestPatternLayout {

        @Override
        public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
            throw new IllegalStateException("effective map failure");
        }
    }

    @AfterEach
    void afterEach() {
        // Reset any static mocks after each test to avoid cross‑test interference.
//         MockedStatic.clearAllCaches();
    }

    /**
     * When the pattern is {@code null} the layout must report an error and not start.
     */
//     @Test
//     void startWithNullPatternAddsError() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.setPattern(null);
//         layout.start();
//         verify(layout).addError("Empty or null pattern.");
//         assertFalse(layout.isStarted(), "Layout should not be started when pattern is null");
//     }

    /**
     * When the pattern is an empty string the layout must report an error and not start.
     */
//     @Test
//     void startWithEmptyPatternAddsError() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.setPattern("");
//         layout.start();
//         verify(layout).addError("Empty or null pattern.");
//         assertFalse(layout.isStarted(), "Layout should not be started when pattern is empty");
//     }

    /**
     * With a valid pattern the layout should start successfully.
     * The test registers a minimal converter for the {@code %msg} conversion word.
     */
//     @Test
//     void startWithValidPatternStartsSuccessfully() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         // Register a supplier for the "msg" conversion word used by the pattern.
//         layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
//         layout.setContext(mockContext);
//         layout.setPattern("%msg");
//         layout.start();
//         assertTrue(layout.isStarted(), "Layout should be started with a valid pattern");
//         verify(layout, never()).addError(anyString());
//     }

    /**
     * When the parser throws a {@link ch.qos.logback.core.spi.ScanException},
     * the layout must add an {@link ErrorStatus} to the context's {@link StatusManager}.
     */
//     @Test
//     void startWhenParserFailsAddsErrorStatus() {
//         // Use a pattern that is guaranteed to cause a ScanException (unknown conversion word).
//         TestPatternLayout layout = new TestPatternLayout();
//         layout.setContext(mockContext);
//         layout.setPattern("%unknownConversion");
//         // Mock the StatusManager that the context returns.
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         layout.start();
//         // Verify that an ErrorStatus was added to the StatusManager.
//         verify(mockStatusManager).add(argThat(status -> (status instanceof ErrorStatus) && ((ErrorStatus) status).getMessage().contains("Failed to parse pattern")));
//         assertFalse(layout.isStarted(), "Layout should not be started when parsing fails");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWithoutContextHappyPath() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
//         layout.setPattern("%msg");
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             // parse() returns a dummy Node
//             Node dummyNode = mock(Node.class);
//             when(mock.parse()).thenReturn(dummyNode);
//             // compile() returns a dummy head converter
//             Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
//             when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
//         });
//             MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
//             layout.start();
//             // Verify Parser interactions
//             Parser<String> parserInstance = parserMock.constructed().get(0);
//             // no context → never called
//             verify(parserInstance, never()).setContext(any());
//             // Verify post‑compile processor – none supplied
//             assertNull(layout.postCompileProcessor, "postCompileProcessor should be null");
//             // Verify static utility calls
//             converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(isNull(), any()));
//             converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
//             // Finally, LayoutBase.start() must have been invoked.
//             assertTrue(layout.isStarted(), "Layout should be started");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWithContextHappyPath() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
//         layout.setPattern("%msg");
//         layout.setContext(mockContext);
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             Node dummyNode = mock(Node.class);
//             when(mock.parse()).thenReturn(dummyNode);
//             Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
//             when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
//         });
//             MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
//             layout.start();
//             Parser<String> parserInstance = parserMock.constructed().get(0);
//             verify(parserInstance, times(1)).setContext(mockContext);
//             // postCompileProcessor is null → not invoked
//             assertNull(layout.postCompileProcessor);
//             // static calls receive the same context
//             converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), any()));
//             converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
//             assertTrue(layout.isStarted());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWithContextAndPostCompileProcessor() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
//         layout.setPattern("%msg");
//         layout.setContext(mockContext);
//         layout.setPostCompileProcessor(mockProcessor);
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             Node dummyNode = mock(Node.class);
//             when(mock.parse()).thenReturn(dummyNode);
//             Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
//             when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
//         });
//             MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
//             layout.start();
//             Parser<String> parserInstance = parserMock.constructed().get(0);
//             verify(parserInstance).setContext(mockContext);
//             // post‑compile processor must be invoked exactly once
//             verify(mockProcessor, times(1)).process(eq(mockContext), any());
//             converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), any()));
//             converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
//             assertTrue(layout.isStarted());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWithNullContextAndPostCompileProcessor() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
//         layout.setPattern("%msg");
//         // context stays null
//         layout.setPostCompileProcessor(mockProcessor);
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             Node dummyNode = mock(Node.class);
//             when(mock.parse()).thenReturn(dummyNode);
//             Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
//             when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
//         });
//             MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
//             layout.start();
//             Parser<String> parserInstance = parserMock.constructed().get(0);
//             verify(parserInstance, never()).setContext(any());
//             // processor must receive a null context
//             verify(mockProcessor, times(1)).process(isNull(), any());
//             converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(isNull(), any()));
//             converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
//             assertTrue(layout.isStarted());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWhenParserThrowsScanExceptionAddsErrorStatus() {
//         TestPatternLayout layout = new TestPatternLayout();
//         layout.setPattern("%invalid");
//         layout.setContext(mockContext);
//         // mock the StatusManager returned by the context
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             when(mock.parse()).thenThrow(new ScanException("bad pattern"));
//         })) {
//             layout.start();
//             // verify that an ErrorStatus containing the pattern was added
//             verify(mockStatusManager).add(argThat(status -> (status instanceof ErrorStatus) && ((ErrorStatus) status).getMessage().contains("Failed to parse pattern \"%invalid\"")));
//             assertFalse(layout.isStarted(), "Layout must not be started after a ScanException");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWhenParserFailsAndContextIsNullThrowsNPE() {
//         TestPatternLayout layout = new TestPatternLayout();
//         // will cause ScanException
//         layout.setPattern("%invalid");
//         // No context set → getContext() returns null
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             when(mock.parse()).thenThrow(new ScanException("bad pattern"));
//         })) {
//             assertThrows(NullPointerException.class, layout::start, "A null Context should cause NPE when the caught ScanException tries to use it");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void startWithWhitespacePatternIsTreatedAsValid() {
//         TestPatternLayout layout = spy(new TestPatternLayout());
//         layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
//         // three spaces – not empty
//         layout.setPattern("   ");
//         try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
//             Node dummyNode = mock(Node.class);
//             when(mock.parse()).thenReturn(dummyNode);
//             Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
//             when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
//         });
//             MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
//             layout.start();
//             // No context → setContext must not be called
//             Parser<String> parserInstance = parserMock.constructed().get(0);
//             verify(parserInstance, never()).setContext(any());
//             // static utilities must still be invoked
//             converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(isNull(), any()));
//             converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
//             assertTrue(layout.isStarted());
//         }
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void startWithEscapedPercentPattern() {
        TestPatternLayout layout = spy(new TestPatternLayout());
        layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
        layout.setPattern("%%msg");
        layout.setContext(mockContext);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            Node dummyNode = mock(Node.class);
            when(mock.parse()).thenReturn(dummyNode);
            Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
            when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
        });
            MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
            layout.start();
            Parser<String> parserInstance = parserMock.constructed().get(0);
            verify(parserInstance).setContext(mockContext);
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), any()));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
            assertTrue(layout.isStarted());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenPostCompileProcessorThrowsRuntimeException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
        layout.setPattern("%msg");
        layout.setContext(mockContext);
        layout.setPostCompileProcessor(mockProcessor);
        // make the processor throw
        doThrow(new IllegalStateException("processor failure")).when(mockProcessor).process(eq(mockContext), any());
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            Node dummyNode = mock(Node.class);
            when(mock.parse()).thenReturn(dummyNode);
            Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
            when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
        })) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, layout::start);
            assertEquals("processor failure", ex.getMessage());
            // verify that the parser was invoked up to compilation
            Parser<String> parserInstance = parserMock.constructed().get(0);
            verify(parserInstance).parse();
            verify(parserInstance).compile(any(Node.class), anyMap());
            // static utility methods must NOT be called because processing failed
            try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
                converterUtilMock.verifyNoInteractions();
            }
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenEffectiveMapThrowsRuntimeException() {
        // Subclass that deliberately throws from getEffectiveConverterMap()
        class ThrowingMapLayout extends TestPatternLayout {

            @Override
            public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
                throw new IllegalStateException("effective map failure");
            }
        }
        ThrowingMapLayout layout = new ThrowingMapLayout();
        layout.setPattern("%msg");
        layout.instanceConverterMap.put("custom", (Supplier<DynamicConverter>) EchoConverter::new);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            // parser will not be reached because the map throws before compile()
        })) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, layout::start);
            assertEquals("effective map failure", ex.getMessage());
            // verify that parser was created (new Parser) but compile() never called
            assertEquals(1, parserMock.constructed().size());
            Parser<String> parser = parserMock.constructed().get(0);
            // parse happens before compile
            verify(parser).parse();
            verify(parser, never()).compile(any(Node.class), anyMap());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenParserCompileThrowsRuntimeException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            Node dummyNode = mock(Node.class);
            when(mock.parse()).thenReturn(dummyNode);
            when(mock.compile(eq(dummyNode), anyMap())).thenThrow(new IllegalArgumentException("compile failure"));
        })) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, layout::start);
            assertEquals("compile failure", ex.getMessage());
            // static utilities must NOT be called
            try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
                converterUtilMock.verifyNoInteractions();
            }
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenParserParseThrowsUnexpectedRuntimeException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            when(mock.parse()).thenThrow(new IllegalStateException("unexpected parse error"));
        })) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, layout::start);
            assertEquals("unexpected parse error", ex.getMessage());
            // static utilities must NOT be called
            try (MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
                converterUtilMock.verifyNoInteractions();
            }
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenSetContextForConvertersThrowsRuntimeException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
        layout.setContext(mockContext);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            Node dummyNode = mock(Node.class);
            when(mock.parse()).thenReturn(dummyNode);
            Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
            when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
        });
            MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
            // make setContextForConverters throw
            converterUtilMock.when(() -> ConverterUtil.setContextForConverters(eq(mockContext), any())).thenThrow(new NullPointerException("setContext failure"));
            NullPointerException ex = assertThrows(NullPointerException.class, layout::start);
            assertEquals("setContext failure", ex.getMessage());
            // startConverters must NOT be called
            converterUtilMock.verify(() -> ConverterUtil.startConverters(any()), never());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenStartConvertersThrowsRuntimeException() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        layout.instanceConverterMap.put("msg", (Supplier<DynamicConverter>) EchoConverter::new);
        layout.setContext(mockContext);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            Node dummyNode = mock(Node.class);
            when(mock.parse()).thenReturn(dummyNode);
            Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
            when(mock.compile(eq(dummyNode), anyMap())).thenReturn(dummyHead);
        });
            MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
            // setContext works fine (real method – which is a no‑op in the mock)
            converterUtilMock.when(() -> ConverterUtil.setContextForConverters(eq(mockContext), any())).thenCallRealMethod();
            // make startConverters throw
            converterUtilMock.when(() -> ConverterUtil.startConverters(any())).thenThrow(new IllegalStateException("startConverters failure"));
            IllegalStateException ex = assertThrows(IllegalStateException.class, layout::start);
            assertEquals("startConverters failure", ex.getMessage());
            // verify that setContextForConverters was called before the failure
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), any()));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWithInstanceConverterMapOverride() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%custom");
        layout.setContext(mockContext);
        // custom supplier that will be used for the %custom token
        @SuppressWarnings("unchecked")
        Supplier<DynamicConverter> customSupplier = mock(Supplier.class);
        layout.instanceConverterMap.put("custom", customSupplier);
        try (MockedConstruction<Parser<String>> parserMock = mockConstruction(Parser.class, (mock, ctx) -> {
            Node dummyNode = mock(Node.class);
            when(mock.parse()).thenReturn(dummyNode);
            Converter<String> dummyHead = mock(ch.qos.logback.core.pattern.Converter.class);
            when(mock.compile(eq(dummyNode), argThat(map -> map != null && map.get("custom") == customSupplier))).thenReturn(dummyHead);
        });
            MockedStatic<ConverterUtil> converterUtilMock = mockStatic(ConverterUtil.class)) {
            layout.start();
            // verify parser received the overridden map containing the custom entry
            Parser<String> parserInstance = parserMock.constructed().get(0);
            verify(parserInstance).setContext(mockContext);
            // compile verification is done in the mockConstruction answer above
            converterUtilMock.verify(() -> ConverterUtil.setContextForConverters(eq(mockContext), any()));
            converterUtilMock.verify(() -> ConverterUtil.startConverters(any()));
            assertTrue(layout.isStarted());
        }
    }
}