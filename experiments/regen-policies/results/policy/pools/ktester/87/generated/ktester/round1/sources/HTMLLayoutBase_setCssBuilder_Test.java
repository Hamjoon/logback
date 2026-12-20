package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_setCssBuilder_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Concrete implementation of the abstract class used only for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are needed for the current tests.
            return new java.util.HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation for testing purposes.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the GC in long test suites.
        layout = null;
    }

    /**
     * Supplies the arguments for {@link #setCssBuilder_variousScenarios(...)}.
     */
    private static Stream<Arguments> setCssBuilderProvider() {
        CssBuilder realBuilder1 = mock(CssBuilder.class);
        CssBuilder realBuilder2 = mock(CssBuilder.class);
        CssBuilder mockBuilder = mock(CssBuilder.class);
        return Stream.of(// 1. set null when never set before
        arguments(null, null, null, "Setting null on a fresh layout should leave cssBuilder null"), // 2. set null after a non‑null builder (clearing)
        arguments(realBuilder1, null, null, "Setting null after a previous builder should clear cssBuilder"), // 3. assign a fresh real CssBuilder
        arguments(null, realBuilder1, realBuilder1, "Assigning a new CssBuilder should be returned unchanged by the getter"), // 4. assign a Mockito mock
        arguments(null, mockBuilder, mockBuilder, "Assigning a mocked CssBuilder should be returned unchanged by the getter"), // 5. replace an existing builder with a different instance
        arguments(realBuilder1, realBuilder2, realBuilder2, "Subsequent setCssBuilder call should replace the previous builder"));
    }

    @Test
    void setCssBuilder_assignsBuilder_correctly() {
        // GIVEN
        CssBuilder mockBuilder = mock(CssBuilder.class);
        // WHEN
        layout.setCssBuilder(mockBuilder);
        // THEN
        assertSame(mockBuilder, layout.getCssBuilder(), "The cssBuilder set via setCssBuilder should be returned by getCssBuilder");
    }

    @Test
    void setCssBuilder_acceptsNull_and_getCssBuilderReturnsNull() {
        // GIVEN
        // ensure a non‑null value first
        layout.setCssBuilder(mock(CssBuilder.class));
        // WHEN
        layout.setCssBuilder(null);
        // THEN
        assertNull(layout.getCssBuilder(), "Setting cssBuilder to null should result in getCssBuilder returning null");
    }

    /**
     * Parameterized test that exercises the various ways {@code setCssBuilder}
     * can be called and verifies that {@code getCssBuilder} returns the expected
     * reference after each call.
     *
     * The test data cover:
     * <ul>
     *   <li>setting {@code null} when nothing was set before</li>
     *   <li>setting {@code null} after a non‑null builder (clearing it)</li>
     *   <li>assigning a fresh {@code CssBuilder} instance</li>
     *   <li>assigning a Mockito mock</li>
     *   <li>re‑assigning a different {@code CssBuilder} (replacement)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("setCssBuilderProvider")
    void setCssBuilder_variousScenarios(CssBuilder first, CssBuilder second, CssBuilder expected, String description) {
        // GIVEN – optional first assignment
        if (first != null) {
            layout.setCssBuilder(first);
        }
        // WHEN – the call under test
        layout.setCssBuilder(second);
        // THEN – the getter must return the expected reference
        assertSame(expected, layout.getCssBuilder(), description);
    }

    @Test
    void setCssBuilder_idempotentSameInstance() {
        // GIVEN
        CssBuilder instanceA = mock(CssBuilder.class);
        layout.setCssBuilder(instanceA);
        // WHEN – set the *same* instance again
        layout.setCssBuilder(instanceA);
        // THEN – the reference must still be the original one
        assertSame(instanceA, layout.getCssBuilder(), "Calling setCssBuilder with the same instance should not change the stored reference");
    }
}
