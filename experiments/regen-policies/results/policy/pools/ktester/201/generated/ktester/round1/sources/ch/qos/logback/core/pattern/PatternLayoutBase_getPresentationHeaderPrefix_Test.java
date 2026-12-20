package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPresentationHeaderPrefix_Test {

    private TestPatternLayout layout;

    /**
     * Concrete subclass used only for testing the protected method.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // For the purpose of this test the default map can be empty.
            return Collections.emptyMap();
        }

        // The method is public in the superclass; keep the same visibility.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // Not used in these tests; return an empty map.
            return Collections.emptyMap();
        }

        // Required abstract method from LayoutBase.
        @Override
        public String doLayout(Object event) {
            // The layout is not used for actual formatting in these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in larger test suites.
        layout = null;
    }

    /**
     * Supplies a stream of configurations together with a human‑readable description.
     * Each configuration mutates the layout in a different way but does not affect
     * the outcome of {@code getPresentationHeaderPrefix()}.
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> layoutConfigurations() {
//         return Stream.of(// 1. Set a non‑empty pattern string.
//         Arguments.of("Pattern set to \"%msg%\"", (Consumer<TestPatternLayout>) l -> l.setPattern("%msg%")), // 2. Enable the flag that would normally cause the pattern to be emitted as a header.
//         Arguments.of("outputPatternAsHeader set to true", (Consumer<TestPatternLayout>) l -> l.setOutputPatternAsHeader(true)), // 3. Provide a mock PostCompileProcessor (not used by the method, but part of the state).
//         Arguments.of("Mock PostCompileProcessor injected", (Consumer<TestPatternLayout>) l -> {
//             PostCompileProcessor<Object> mockProcessor = event -> {
//             };
//             l.setPostCompileProcessor(mockProcessor);
//         }), // 4. Call start() to transition the layout to the started state.
//         Arguments.of("Layout started", (Consumer<TestPatternLayout>) TestPatternLayout::start));
//     }

    @Test
    void getPresentationHeaderPrefix_returnsEmptyString() {
        // When
        String prefix = layout.getPresentationHeaderPrefix();
        // Then
        assertEquals(CoreConstants.EMPTY_STRING, prefix, "PatternLayoutBase#getPresentationHeaderPrefix() should return CoreConstants.EMPTY_STRING");
    }

    /**
     * Simple sanity check – the method must return an empty string when the layout
     * is in its default state.
     */
    @Test
    void getPresentationHeaderPrefix_returnsEmptyString_byDefault() {
        // When
        String prefix = layout.getPresentationHeaderPrefix();
        // Then
        assertEquals(CoreConstants.EMPTY_STRING, prefix, "PatternLayoutBase#getPresentationHeaderPrefix() should return CoreConstants.EMPTY_STRING");
    }

    /**
     * Parameterized test that runs the same assertion after mutating the layout
     * in various ways. The method under test must remain unaffected.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("layoutConfigurations")
    void getPresentationHeaderPrefix_alwaysReturnsEmptyString(String description, Consumer<TestPatternLayout> configurator) {
        // Arrange – apply the specific configuration to the layout instance.
        configurator.accept(layout);
        // Act
        String prefix = layout.getPresentationHeaderPrefix();
        // Assert – the result must always be the empty constant.
        assertEquals(CoreConstants.EMPTY_STRING, prefix, () -> "After configuration [" + description + "] the prefix should still be empty");
    }
}