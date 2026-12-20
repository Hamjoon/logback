package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setContextForConverters_Test {

    @Mock
    private Context mockContext;

    @Mock
    private Converter<Object> mockHead;

    private TestPatternLayoutBase layout;

    /**
     * Concrete implementation of the abstract {@link PatternLayoutBase} used for testing.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        // The abstract method from LayoutBase that must be implemented.
        @Override
        public String doLayout(Object event) {
            // For the purpose of these tests the actual layout output is irrelevant.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayoutBase();
        // LayoutBase (the superclass of PatternLayoutBase) provides a setContext method.
        // We use reflection only if the method is not public; however, in Logback it is public.
        layout.setContext(mockContext);
        layout = new TestPatternLayoutBase();
        // By default we give the layout a non‑null context; individual tests can override.
        layout.setContext(mockContext);
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(NullPointerException.class), // AssertionError is a subclass of Error
        Arguments.of(IllegalArgumentException.class), Arguments.of(AssertionError.class));
    }

    @Test
    void setContextForConverters_delegatesToConverterUtil() {
        // GIVEN – a mocked static version of ConverterUtil
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // WHEN – the method under test is invoked
            layout.setContextForConverters(mockHead);
            // THEN – ConverterUtil.setContextForConverters must be called with the layout's context and the head
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, mockHead), times(1));
        }
    }

    @Test
    void setContextForConverters_delegatesToConverterUtil_nonNullHeadAndContext() {
        // GIVEN a mocked static version of ConverterUtil
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // WHEN the method under test is invoked
            layout.setContextForConverters(mockHead);
            // THEN ConverterUtil.setContextForConverters must be called once with the layout's context and the head
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, mockHead), times(1));
        }
    }

    @Test
    void setContextForConverters_delegatesToConverterUtil_nullHeadNonNullContext() {
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setContextForConverters(null);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, null), times(1));
        }
    }

    @Test
    void setContextForConverters_delegatesToConverterUtil_nonNullHeadNullContext() {
        // arrange: layout without a context
        layout.setContext(null);
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setContextForConverters(mockHead);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(null, mockHead), times(1));
        }
    }

    @Test
    void setContextForConverters_delegatesToConverterUtil_bothNull() {
        layout.setContext(null);
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setContextForConverters(null);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(null, null), times(1));
        }
    }

    @Test
    void setContextForConverters_multipleInvocations_areAllDelegated() {
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.setContextForConverters(mockHead);
            layout.setContextForConverters(mockHead);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, mockHead), times(2));
        }
    }

    @Test
    void setContextForConverters_propagatesRuntimeExceptionFromUtil() {
        RuntimeException runtimeException = new RuntimeException("boom");
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            mockedUtil.when(() -> ConverterUtil.setContextForConverters(mockContext, mockHead)).thenThrow(runtimeException);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> layout.setContextForConverters(mockHead));
            assertSame(runtimeException, thrown, "Exception should propagate unchanged");
        }
    }

    @ParameterizedTest(name = "setContextForConverters propagates {0}")
    @MethodSource("exceptionProvider")
    void setContextForConverters_propagatesVariousExceptions(Class<? extends Throwable> exceptionClass) {
        Throwable toThrow;
        try {
            toThrow = exceptionClass.getDeclaredConstructor(String.class).newInstance("simulated");
        } catch (Exception e) {
            fail("Failed to instantiate exception of type " + exceptionClass, e);
            return;
        }
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            mockedUtil.when(() -> ConverterUtil.setContextForConverters(mockContext, mockHead)).thenThrow(toThrow);
            Throwable thrown = assertThrows(exceptionClass, () -> layout.setContextForConverters(mockHead));
            assertSame(toThrow, thrown, "Exception should propagate unchanged");
        }
    }
}
