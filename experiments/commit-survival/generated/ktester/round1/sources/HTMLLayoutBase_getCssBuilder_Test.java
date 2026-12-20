package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getCssBuilder_Test {

    private TestHTMLLayoutBase layout;

    private CssBuilder mockCssBuilder;

    /**
     * Concrete implementation of the abstract {@link HTMLLayoutBase} for testing.
     * Only the {@code doLayout} method is required to be implemented; the body can be
     * trivial because the tests focus on the CSS‑builder getter / setter.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<String> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the content is irrelevant for these tests.
            return new HashMap<>();
        }

        @Override
        public String doLayout(String event) {
            // A minimal implementation sufficient for the abstract contract.
            // The actual layout of the event is not exercised by the tests.
            return event == null ? "" : event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
        mockCssBuilder = mock(CssBuilder.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        layout = null;
        mockCssBuilder = null;
    }

    /**
     * Supplies two arguments for the parameterized test:
     * <ul>
     *   <li>a mocked {@link CssBuilder} instance</li>
     *   <li>{@code null}, to verify that the setter can clear the field</li>
     * </ul>
     *
     * @return a stream of arguments for {@link #getCssBuilder_ShouldReflectSetterValue(CssBuilder)}
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> cssBuilderProvider() {
        CssBuilder mockedBuilder = mock(CssBuilder.class);
        return Stream.of(arguments(mockedBuilder), arguments((CssBuilder) null));
    }

    @Test
    void getCssBuilder_ShouldReturnNull_WhenNotSet() {
        // Given – a freshly created layout (set up in @BeforeEach)
        // When
        CssBuilder result = layout.getCssBuilder();
        // Then
        assertNull(result, "cssBuilder should be null before it is set");
    }

    @Test
    void getCssBuilder_ShouldReturnSameInstance_AsSetViaSetter() {
        // Given
        layout.setCssBuilder(mockCssBuilder);
        // When
        CssBuilder result = layout.getCssBuilder();
        // Then
        assertSame(mockCssBuilder, result, "cssBuilder returned by getter should be the same instance set by setter");
    }

    /**
     * Parameterized test that verifies the getter reflects whatever value
     * (including {@code null}) is supplied to the setter.
     *
     * @param input the {@link CssBuilder} instance (or {@code null}) passed to {@code setCssBuilder}
     */
    @ParameterizedTest(name = "[{index}] setCssBuilder({0}) → getCssBuilder() returns same")
    @MethodSource("cssBuilderProvider")
    void getCssBuilder_ShouldReflectSetterValue(CssBuilder input) {
        // When
        layout.setCssBuilder(input);
        CssBuilder result = layout.getCssBuilder();
        // Then
        assertSame(input, result, "Getter should return exactly the instance (or null) that was set");
    }
}
