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
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
// <-- added
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PatternLayoutBase_setContextForConverters_Test {

    private TestPatternLayoutBase layout;

    @Mock
    private Context mockContext;

    @Mock
    private Converter<String> mockHeadConverter;

    /**
     * Concrete subclass that exposes the protected method for testing.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        // PatternLayoutBase requires this method to be implemented.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /**
         * Helper that simply delegates to the protected method in the super‑class.
         */
        void callSetContextForConverters(Converter<String> head) {
            super.setContextForConverters(head);
        }

        // PatternLayoutBase requires a concrete layout implementation.
        @Override
        public String doLayout(String event) {
            // For the purpose of these tests the actual layout is irrelevant.
            return "";
        }
    }

    /**
     * Minimal concrete {@link Converter} used in the tests.
     */
    private static class TestConverter extends Converter<String> {

        private final String name;

        TestConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(String event) {
            // No real conversion is needed for these tests.
            return null;
        }
    }

    /**
     * Simple holder for the parameterised test arguments (kept for possible future use).
     */
    @SuppressWarnings("unused")
    private static class ArgumentsHolder {

        final Converter<String> head;

        final Context ctx;

        final String description;

        ArgumentsHolder(Converter<String> head, Context ctx, String description) {
            this.head = head;
            this.ctx = ctx;
            this.description = description;
        }

        Converter<String> getHead() {
            return head;
        }

        Context getCtx() {
            return ctx;
        }

        String getDescription() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked Context.
        layout = new TestPatternLayoutBase();
        layout.setContext(mockContext);
    }

    /* --------------------------------------------------------------
     *  Parameterized version covering the four combinations of nulls
     * -------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> provideArguments() {
//         // Create a fresh mock for the context that will be used in the arguments.
//         Context mockCtx = mock(Context.class);
//         return Stream.of(Arguments.of(new TestConverter("a"), mockCtx, "both non‑null"), Arguments.of(null, mockCtx, "null head"), Arguments.of(new TestConverter("b"), null, "null context"), Arguments.of(null, null, "both null"));
//     }

    @Test
    void setContextForConverters_delegatesToConverterUtil() {
        // Mock the static method in ConverterUtil.
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // When the protected method is invoked, it should forward the call.
            layout.callSetContextForConverters(mockHeadConverter);
            // Verify that the static utility method received the exact arguments.
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, mockHeadConverter));
        }
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – non‑null context and non‑null head
     * -------------------------------------------------------------- */
    @Test
    void setContextForConverters_delegatesToConverterUtil_normal() {
        // GIVEN a real TestConverter instance
        TestConverter testConverter = new TestConverter("test");
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // WHEN the protected method is invoked
            layout.callSetContextForConverters(testConverter);
            // THEN ConverterUtil receives exactly the layout's Context and the converter
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, testConverter));
        }
    }

    /* --------------------------------------------------------------
     *  Null head argument
     * -------------------------------------------------------------- */
    @Test
    void setContextForConverters_delegatesToConverterUtil_nullHead() {
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // head is null – the method should still forward the Context
            layout.callSetContextForConverters(null);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(mockContext, null));
        }
    }

    /* --------------------------------------------------------------
     *  Null context (layout has no Context set)
     * -------------------------------------------------------------- */
    @Test
    void setContextForConverters_delegatesToConverterUtil_nullContext() {
        // GIVEN a layout with a null Context
        layout.setContext(null);
        TestConverter testConverter = new TestConverter("test");
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // WHEN the method is invoked
            layout.callSetContextForConverters(testConverter);
            // THEN the static util receives a null Context and the converter
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(null, testConverter));
        }
    }

    /* --------------------------------------------------------------
     *  Null context and null head together
     * -------------------------------------------------------------- */
    @Test
    void setContextForConverters_delegatesToConverterUtil_nullContextAndNullHead() {
        // explicit null Context
        layout.setContext(null);
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.callSetContextForConverters(null);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(null, null));
        }
    }

    /* --------------------------------------------------------------
     *  Exception propagation from ConverterUtil
     * -------------------------------------------------------------- */
    @Test
    void setContextForConverters_propagatesRuntimeExceptionFromUtil() {
        TestConverter testConverter = new TestConverter("test");
        RuntimeException expected = new RuntimeException("simulated failure");
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            // Configure the static method to throw the exception
            mockedUtil.when(() -> ConverterUtil.setContextForConverters(mockContext, testConverter)).thenThrow(expected);
            // The exception must propagate unchanged
            RuntimeException actual = assertThrows(RuntimeException.class, () -> layout.callSetContextForConverters(testConverter));
            assertSame(expected, actual, "Exception should be propagated without alteration");
        }
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("provideArguments")
    void setContextForConverters_parameterized(Converter<String> head, Context ctx, String description) {
        // Adjust the layout's context according to the parameter set
        layout.setContext(ctx);
        try (MockedStatic<ConverterUtil> mockedUtil = mockStatic(ConverterUtil.class)) {
            layout.callSetContextForConverters(head);
            mockedUtil.verify(() -> ConverterUtil.setContextForConverters(ctx, head));
        }
    }
}